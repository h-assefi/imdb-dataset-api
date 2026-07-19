package com.h.asefi.imdb_dataset_api.application.usecase.impl;

import com.h.asefi.imdb_dataset_api.application.usecase.FindBestTitlesByGenrePerYearUseCase;
import com.h.asefi.imdb_dataset_api.domain.model.BestTitleOfYear;
import com.h.asefi.imdb_dataset_api.domain.repository.TitleQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class FindBestTitlesByGenrePerYearService implements FindBestTitlesByGenrePerYearUseCase {

    private final TitleQueryRepository titleQueryRepository;

    public FindBestTitlesByGenrePerYearService(TitleQueryRepository titleQueryRepository) {
        this.titleQueryRepository = titleQueryRepository;
    }

    @Override
    public List<BestTitleOfYear> execute(String genre, int topNPerYear) {
        if (!StringUtils.hasText(genre)) {
            throw new IllegalArgumentException("genre is required");
        }
        if (topNPerYear <= 0 || topNPerYear > 50) {
            throw new IllegalArgumentException("topNPerYear must be between 1 and 50");
        }
        String normalized = capitalize(genre.trim());
        return titleQueryRepository.findBestTitlesPerYearByGenre(normalized, topNPerYear);
    }

    private static String capitalize(String s) {
        if (s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }
}
