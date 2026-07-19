package com.h.asefi.imdb_dataset_api.presentation.controller;

import com.h.asefi.imdb_dataset_api.application.usecase.FindTitlesWithSameLivingDirectorAndWriterUseCase;
import com.h.asefi.imdb_dataset_api.domain.model.DirectorWriterCredit;
import com.h.asefi.imdb_dataset_api.domain.model.PageResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TitleController extends BaseController{

    private final FindTitlesWithSameLivingDirectorAndWriterUseCase useCase;

    private static final String GET_TITLES_SAME_LIVING_DIRECTOR_AND_WRITER_URL = "/titles/same-director-writer-alive";

    public TitleController(FindTitlesWithSameLivingDirectorAndWriterUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping(GET_TITLES_SAME_LIVING_DIRECTOR_AND_WRITER_URL)
    public PageResult<DirectorWriterCredit> sameDirectorAndWriterAlive(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return useCase.execute(page, size);
    }
}
