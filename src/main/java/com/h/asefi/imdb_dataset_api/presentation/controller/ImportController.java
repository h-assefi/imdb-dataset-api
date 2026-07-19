package com.h.asefi.imdb_dataset_api.presentation.controller;

import com.h.asefi.imdb_dataset_api.application.usecase.ImportDatasetUseCase;
import com.h.asefi.imdb_dataset_api.domain.model.ImportSummary;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
public class ImportController extends BaseController{

    private final ImportDatasetUseCase importDatasetUseCase;

    private static final String IMPORT_DATASET_URL = "/import";
    private static final String IMPORT_SAMPLE_DATASET_URL = "/import/sample";
    private static final String GET_IMPORT_DATASET_STATUS_URL = "/import/status";

    public ImportController(ImportDatasetUseCase importDatasetUseCase) {
        this.importDatasetUseCase = importDatasetUseCase;
    }

    @PostMapping(IMPORT_DATASET_URL)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ImportSummary startImport(@RequestParam(required = false) String directory) {
        Path dir = directory != null ? Paths.get(directory) : Paths.get("./imdb-data");
        importDatasetUseCase.importFrom(dir);
        return importDatasetUseCase.lastImportStatus();
    }

    @PostMapping(IMPORT_SAMPLE_DATASET_URL)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ImportSummary startSampleImport() {
        importDatasetUseCase.importSampleDataset();
        return importDatasetUseCase.lastImportStatus();
    }

    @GetMapping(GET_IMPORT_DATASET_STATUS_URL)
    public ImportSummary status() {
        return importDatasetUseCase.lastImportStatus();
    }
}
