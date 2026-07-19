package com.h.asefi.imdb_dataset_api.domain.model;

public record DirectorWriterCredit(
        String tconst,
        String primaryTitle,
        Integer startYear,
        String personNconst,
        String personName
) {
}
