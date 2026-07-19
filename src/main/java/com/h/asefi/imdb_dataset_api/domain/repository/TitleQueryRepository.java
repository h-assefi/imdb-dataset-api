package com.h.asefi.imdb_dataset_api.domain.repository;

import com.h.asefi.imdb_dataset_api.domain.model.BestTitleOfYear;
import com.h.asefi.imdb_dataset_api.domain.model.CommonTitle;
import com.h.asefi.imdb_dataset_api.domain.model.DirectorWriterCredit;
import com.h.asefi.imdb_dataset_api.domain.model.PageResult;

import java.util.List;

public interface TitleQueryRepository {

    PageResult<DirectorWriterCredit> findTitlesWithSameLivingDirectorAndWriter(int page, int size);

    List<CommonTitle> findCommonTitlesForActors(String actor1, String actor2);

    List<BestTitleOfYear> findBestTitlesPerYearByGenre(String genre, int topNPerYear);
}
