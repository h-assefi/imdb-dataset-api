package com.h.asefi.imdb_dataset_api.presentation.controller;

import com.h.asefi.imdb_dataset_api.application.dto.RequestStats;
import com.h.asefi.imdb_dataset_api.infrastructure.web.RequestCounter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatsController extends BaseController{

    private final RequestCounter requestCounter;

    private static final String GET_REQUEST_STATS_URL = "/stats/requests";

    public StatsController(RequestCounter requestCounter) {
        this.requestCounter = requestCounter;
    }

    @GetMapping(GET_REQUEST_STATS_URL)
    public RequestStats requestStats() {
        return new RequestStats(requestCounter.getCount(), requestCounter.getStartedAt());
    }
}
