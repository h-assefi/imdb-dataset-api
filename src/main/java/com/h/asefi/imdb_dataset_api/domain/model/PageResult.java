package com.h.asefi.imdb_dataset_api.domain.model;

import java.util.List;

public record PageResult<T>(List<T> content, int page, int size, long totalElements) {

    public int totalPages() {
        return size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
    }
}
