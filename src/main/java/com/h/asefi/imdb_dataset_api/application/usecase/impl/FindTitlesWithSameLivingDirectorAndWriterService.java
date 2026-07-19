package com.h.asefi.imdb_dataset_api.application.usecase.impl;

import com.h.asefi.imdb_dataset_api.application.usecase.FindTitlesWithSameLivingDirectorAndWriterUseCase;
import com.h.asefi.imdb_dataset_api.domain.model.DirectorWriterCredit;
import com.h.asefi.imdb_dataset_api.domain.model.PageResult;
import com.h.asefi.imdb_dataset_api.domain.repository.TitleQueryRepository;
import org.springframework.stereotype.Service;

@Service
public class FindTitlesWithSameLivingDirectorAndWriterService
        implements FindTitlesWithSameLivingDirectorAndWriterUseCase {

    private final TitleQueryRepository titleQueryRepository;

    public FindTitlesWithSameLivingDirectorAndWriterService(TitleQueryRepository titleQueryRepository) {
        this.titleQueryRepository = titleQueryRepository;
    }

    @Override
    public PageResult<DirectorWriterCredit> execute(int page, int size) {
        if (page < 0) throw new IllegalArgumentException("page must be >= 0");
        if (size <= 0 || size > 500) throw new IllegalArgumentException("size must be between 1 and 500");
        return titleQueryRepository.findTitlesWithSameLivingDirectorAndWriter(page, size);
    }
}
