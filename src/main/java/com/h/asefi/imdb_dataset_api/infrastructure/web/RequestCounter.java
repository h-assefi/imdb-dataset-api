package com.h.asefi.imdb_dataset_api.infrastructure.web;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class RequestCounter {

    private final AtomicLong count = new AtomicLong(0);
    private final Instant startedAt = Instant.now();

    public void increment() {
        count.incrementAndGet();
    }

    public long getCount() {
        return count.get();
    }

    public Instant getStartedAt() {
        return startedAt;
    }
}
