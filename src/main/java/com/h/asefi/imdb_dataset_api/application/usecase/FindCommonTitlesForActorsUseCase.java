package com.h.asefi.imdb_dataset_api.application.usecase;

import com.h.asefi.imdb_dataset_api.domain.model.CommonTitle;

import java.util.List;

public interface FindCommonTitlesForActorsUseCase {

    List<CommonTitle> execute(String actor1, String actor2);
}
