package com.h.asefi.imdb_dataset_api.domain.model;

import java.time.Instant;

public record ImportSummary(
        Instant startedAt,
        Instant finishedAt,
        String status,
        long namesImported,
        long titlesImported,
        long crewRowsImported,
        long principalsImported,
        long ratingsImported,
        String detail
) {
}
