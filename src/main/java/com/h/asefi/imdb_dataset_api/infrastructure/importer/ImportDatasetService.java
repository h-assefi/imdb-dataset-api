package com.h.asefi.imdb_dataset_api.infrastructure.importer;

import com.h.asefi.imdb_dataset_api.application.usecase.ImportDatasetUseCase;
import com.h.asefi.imdb_dataset_api.domain.model.ImportSummary;
import com.h.asefi.imdb_dataset_api.domain.repository.DatasetWriteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ResourceLoader;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Infrastructure-side implementation of {@link ImportDatasetUseCase}.
 * <p>
 * Lives in the infrastructure layer (rather than application) because it is
 * fundamentally about I/O (reading files off disk / classpath) - the use case
 * *contract* is what the application layer owns; this class is a plugin behind it.
 * <p>
 * Runs asynchronously and streams each source file in fixed-size batches
 * straight into JDBC batch inserts, so memory usage stays flat regardless of
 * dataset size and the HTTP call that triggered the import returns immediately.
 */
@Service
public class ImportDatasetService implements ImportDatasetUseCase {

    private static final Logger log = LoggerFactory.getLogger(ImportDatasetService.class);

    private final DatasetWriteRepository writeRepository;
    private final ResourceLoader resourceLoader;
    private final int batchSize;
    private final String sampleDirectory;

    private final AtomicReference<ImportSummary> lastImport =
            new AtomicReference<>(new ImportSummary(null, null, "NEVER_RUN", 0, 0, 0, 0, 0, "No import has run yet."));

    public ImportDatasetService(DatasetWriteRepository writeRepository,
                                 ResourceLoader resourceLoader,
                                 @Value("${imdb.import.batch-size:5000}") int batchSize,
                                 @Value("${imdb.import.sample-directory:classpath:sample-data}") String sampleDirectory) {
        this.writeRepository = writeRepository;
        this.resourceLoader = resourceLoader;
        this.batchSize = batchSize;
        this.sampleDirectory = sampleDirectory;
    }

    @Override
    @Async
    public CompletableFuture<ImportSummary> importFrom(Path directory) {
        return CompletableFuture.completedFuture(runImport(
                directory.resolve("name.basics.tsv.gz"), directory.resolve("name.basics.tsv"),
                directory.resolve("title.basics.tsv.gz"), directory.resolve("title.basics.tsv"),
                directory.resolve("title.crew.tsv.gz"), directory.resolve("title.crew.tsv"),
                directory.resolve("title.principals.tsv.gz"), directory.resolve("title.principals.tsv"),
                directory.resolve("title.ratings.tsv.gz"), directory.resolve("title.ratings.tsv")
        ));
    }

    @Override
    @Async
    public CompletableFuture<ImportSummary> importSampleDataset() {
        try {
            Path tempDir = Files.createTempDirectory("imdb-sample");
            copyClasspathResource("name.basics.sample.tsv", tempDir.resolve("name.basics.tsv"));
            copyClasspathResource("title.basics.sample.tsv", tempDir.resolve("title.basics.tsv"));
            copyClasspathResource("title.crew.sample.tsv", tempDir.resolve("title.crew.tsv"));
            copyClasspathResource("title.principals.sample.tsv", tempDir.resolve("title.principals.tsv"));
            copyClasspathResource("title.ratings.sample.tsv", tempDir.resolve("title.ratings.tsv"));
            return CompletableFuture.completedFuture(runImport(
                    tempDir.resolve("name.basics.tsv.gz"), tempDir.resolve("name.basics.tsv"),
                    tempDir.resolve("title.basics.tsv.gz"), tempDir.resolve("title.basics.tsv"),
                    tempDir.resolve("title.crew.tsv.gz"), tempDir.resolve("title.crew.tsv"),
                    tempDir.resolve("title.principals.tsv.gz"), tempDir.resolve("title.principals.tsv"),
                    tempDir.resolve("title.ratings.tsv.gz"), tempDir.resolve("title.ratings.tsv")
            ));
        } catch (IOException e) {
            ImportSummary failure = new ImportSummary(Instant.now(), Instant.now(), "FAILED",
                    0, 0, 0, 0, 0, "Could not stage sample dataset: " + e.getMessage());
            lastImport.set(failure);
            return CompletableFuture.completedFuture(failure);
        }
    }

    @Override
    public ImportSummary lastImportStatus() {
        return lastImport.get();
    }

    private void copyClasspathResource(String name, Path target) throws IOException {
        try (InputStream in = resourceLoader.getResource(sampleDirectory + "/" + name).getInputStream()) {
            Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private ImportSummary runImport(Path namesGz, Path names,
                                     Path titlesGz, Path titles,
                                     Path crewGz, Path crew,
                                     Path principalsGz, Path principals,
                                     Path ratingsGz, Path ratings) {
        Instant start = Instant.now();
        log.info("Starting IMDB dataset import...");
        lastImport.set(new ImportSummary(start, null, "RUNNING", 0, 0, 0, 0, 0, "Import in progress"));

        try {
            writeRepository.clearAll();

            long namesCount = importFile(namesGz, names, writeRepository::insertNames);
            log.info("Imported {} names", namesCount);

            long titlesCount = importFile(titlesGz, titles, writeRepository::insertTitlesAndGenres);
            log.info("Imported {} titles", titlesCount);

            long crewCount = importFile(crewGz, crew, writeRepository::insertCrew);
            log.info("Imported {} crew rows", crewCount);

            long principalsCount = importFile(principalsGz, principals, writeRepository::insertPrincipals);
            log.info("Imported {} principal rows", principalsCount);

            long ratingsCount = importFile(ratingsGz, ratings, writeRepository::insertRatings);
            log.info("Imported {} rating rows", ratingsCount);

            ImportSummary summary = new ImportSummary(start, Instant.now(), "COMPLETED",
                    namesCount, titlesCount, crewCount, principalsCount, ratingsCount,
                    "Import completed successfully.");
            lastImport.set(summary);
            return summary;
        } catch (Exception e) {
            log.error("Import failed", e);
            ImportSummary failure = new ImportSummary(start, Instant.now(), "FAILED",
                    0, 0, 0, 0, 0, "Import failed: " + e.getMessage());
            lastImport.set(failure);
            return failure;
        }
    }

    private long importFile(Path gzPath, Path plainPath, RowBatchInserter inserter) throws IOException {
        Path toRead = Files.exists(gzPath) ? gzPath : plainPath;
        long[] total = {0};
        TsvFileReader.streamBatches(toRead, batchSize, batch -> total[0] += inserter.insert(batch));
        return total[0];
    }

    @FunctionalInterface
    private interface RowBatchInserter {
        long insert(java.util.List<String[]> rows);
    }
}
