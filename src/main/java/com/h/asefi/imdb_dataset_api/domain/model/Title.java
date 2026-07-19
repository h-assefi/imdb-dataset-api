package com.h.asefi.imdb_dataset_api.domain.model;

public record Title(
        String tconst,
        String titleType,
        String primaryTitle,
        String originalTitle,
        boolean adult,
        Integer startYear,
        Integer endYear,
        Integer runtimeMinutes
) {
}
