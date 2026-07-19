package com.h.asefi.imdb_dataset_api.application.usecase;

import com.h.asefi.imdb_dataset_api.domain.model.Person;

import java.util.List;

public interface PersonLookupUseCase {

    List<Person> searchByName(String namePart, int limit);
}
