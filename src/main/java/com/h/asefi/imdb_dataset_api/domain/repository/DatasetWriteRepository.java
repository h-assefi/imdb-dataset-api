package com.h.asefi.imdb_dataset_api.domain.repository;

import java.util.List;

public interface DatasetWriteRepository {

    void clearAll();

    long insertNames(List<String[]> rows);

    long insertTitlesAndGenres(List<String[]> rows);

    long insertCrew(List<String[]> rows);

    long insertPrincipals(List<String[]> rows);

    long insertRatings(List<String[]> rows);
}
