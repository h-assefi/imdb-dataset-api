package com.h.asefi.imdb_dataset_api.presentation.controller;

import com.h.asefi.imdb_dataset_api.application.usecase.FindCommonTitlesForActorsUseCase;
import com.h.asefi.imdb_dataset_api.application.usecase.PersonLookupUseCase;
import com.h.asefi.imdb_dataset_api.domain.model.CommonTitle;
import com.h.asefi.imdb_dataset_api.domain.model.Person;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ActorController extends BaseController {

    private final FindCommonTitlesForActorsUseCase commonTitlesUseCase;
    private final PersonLookupUseCase personLookupUseCase;

    private final static String GET_COMMON_TITLES_OF_TWO_ACTORS_URL = "/actors/common-titles";
    private final static String SEARCH_ACTORS_URL = "/actors/search";

    public ActorController(FindCommonTitlesForActorsUseCase commonTitlesUseCase,
                            PersonLookupUseCase personLookupUseCase) {
        this.commonTitlesUseCase = commonTitlesUseCase;
        this.personLookupUseCase = personLookupUseCase;
    }

    @GetMapping(GET_COMMON_TITLES_OF_TWO_ACTORS_URL)
    public List<CommonTitle> commonTitles(@RequestParam String actor1, @RequestParam String actor2) {
        return commonTitlesUseCase.execute(actor1, actor2);
    }

    @GetMapping(SEARCH_ACTORS_URL)
    public List<Person> search(@RequestParam String name,
                                @RequestParam(defaultValue = "20") int limit) {
        return personLookupUseCase.searchByName(name, limit);
    }
}
