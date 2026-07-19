package com.h.asefi.imdb_dataset_api.application.dto;

import java.time.Instant;

public record RequestStats(long requestsSinceLastStartup, Instant applicationStartedAt) {
}
