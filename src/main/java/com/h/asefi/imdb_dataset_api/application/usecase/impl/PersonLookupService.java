package com.h.asefi.imdb_dataset_api.application.usecase.impl;

import com.h.asefi.imdb_dataset_api.application.usecase.PersonLookupUseCase;
import com.h.asefi.imdb_dataset_api.domain.model.Person;
import com.h.asefi.imdb_dataset_api.domain.repository.PersonSearchRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PersonLookupService implements PersonLookupUseCase {

    private final PersonSearchRepository personSearchRepository;

    public PersonLookupService(PersonSearchRepository personSearchRepository) {
        this.personSearchRepository = personSearchRepository;
    }

    @Override
    public List<Person> searchByName(String namePart, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        return personSearchRepository.searchByName(namePart, safeLimit);
    }
}
