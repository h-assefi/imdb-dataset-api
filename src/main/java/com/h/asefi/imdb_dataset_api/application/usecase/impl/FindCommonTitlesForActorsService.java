package com.h.asefi.imdb_dataset_api.application.usecase.impl;

import com.h.asefi.imdb_dataset_api.application.usecase.FindCommonTitlesForActorsUseCase;
import com.h.asefi.imdb_dataset_api.domain.model.CommonTitle;
import com.h.asefi.imdb_dataset_api.domain.repository.TitleQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class FindCommonTitlesForActorsService implements FindCommonTitlesForActorsUseCase {

    private final TitleQueryRepository titleQueryRepository;

    public FindCommonTitlesForActorsService(TitleQueryRepository titleQueryRepository) {
        this.titleQueryRepository = titleQueryRepository;
    }

    @Override
    public List<CommonTitle> execute(String actor1, String actor2) {
        if (!StringUtils.hasText(actor1) || !StringUtils.hasText(actor2)) {
            throw new IllegalArgumentException("both actor ids are required");
        }
        if (actor1.equalsIgnoreCase(actor2)) {
            throw new IllegalArgumentException("the two actor ids must be different");
        }
        return titleQueryRepository.findCommonTitlesForActors(actor1.trim(), actor2.trim());
    }
}
