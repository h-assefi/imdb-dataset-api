package com.h.asefi.imdb_dataset_api.presentation.controller;

import com.h.asefi.imdb_dataset_api.application.usecase.FindBestTitlesByGenrePerYearUseCase;
import com.h.asefi.imdb_dataset_api.domain.model.BestTitleOfYear;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GenreController extends BaseController{

    private final FindBestTitlesByGenrePerYearUseCase useCase;
    private final static String GET_EACH_GENRES_BEST_TITLE_OF_YEAR = "/genres/{genre}/best-titles-per-year";

    public GenreController(FindBestTitlesByGenrePerYearUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping(GET_EACH_GENRES_BEST_TITLE_OF_YEAR)
    public List<BestTitleOfYear> bestTitlesOfTheYear(
            @PathVariable String genre,
            @RequestParam(defaultValue = "1") int topN) {
        return useCase.execute(genre, topN);
    }
}
