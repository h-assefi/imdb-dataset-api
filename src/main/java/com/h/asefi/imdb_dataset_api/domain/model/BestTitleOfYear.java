package com.h.asefi.imdb_dataset_api.domain.model;

public record BestTitleOfYear(
        String tconst,
        String primaryTitle,
        Integer startYear,
        Double averageRating,
        Integer numVotes,
        Double score
) {
}
