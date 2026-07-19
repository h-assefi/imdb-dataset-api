package com.h.asefi.imdb_dataset_api.application.usecase;

import com.h.asefi.imdb_dataset_api.domain.model.DirectorWriterCredit;
import com.h.asefi.imdb_dataset_api.domain.model.PageResult;

public interface FindTitlesWithSameLivingDirectorAndWriterUseCase {

    PageResult<DirectorWriterCredit> execute(int page, int size);
}
