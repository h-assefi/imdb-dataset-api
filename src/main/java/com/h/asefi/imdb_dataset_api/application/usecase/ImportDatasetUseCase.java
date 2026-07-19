package com.h.asefi.imdb_dataset_api.application.usecase;

import com.h.asefi.imdb_dataset_api.domain.model.ImportSummary;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public interface ImportDatasetUseCase {

    CompletableFuture<ImportSummary> importFrom(Path directory);

    CompletableFuture<ImportSummary> importSampleDataset();

    ImportSummary lastImportStatus();
}
