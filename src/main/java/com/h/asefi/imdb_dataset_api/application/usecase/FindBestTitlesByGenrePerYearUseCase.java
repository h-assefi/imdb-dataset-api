package com.h.asefi.imdb_dataset_api.application.usecase;

import com.h.asefi.imdb_dataset_api.domain.model.BestTitleOfYear;

import java.util.List;

public interface FindBestTitlesByGenrePerYearUseCase {

    List<BestTitleOfYear> execute(String genre, int topNPerYear);
}
