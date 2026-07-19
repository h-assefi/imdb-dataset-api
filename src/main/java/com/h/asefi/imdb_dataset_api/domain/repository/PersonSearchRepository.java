package com.h.asefi.imdb_dataset_api.domain.repository;

import com.h.asefi.imdb_dataset_api.domain.model.Person;

import java.util.List;

public interface PersonSearchRepository {

    List<Person> searchByName(String name, int limit);
}
