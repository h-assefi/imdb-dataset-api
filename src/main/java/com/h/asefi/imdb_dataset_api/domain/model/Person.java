package com.h.asefi.imdb_dataset_api.domain.model;

public record Person(
        String nconst,
        String primaryName,
        Integer birthYear,
        Integer deathYear
) {
}
