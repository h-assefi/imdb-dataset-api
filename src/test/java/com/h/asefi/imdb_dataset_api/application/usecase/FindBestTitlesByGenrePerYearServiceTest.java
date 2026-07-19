package com.h.asefi.imdb_dataset_api.application.usecase;

import com.h.asefi.imdb_dataset_api.application.usecase.impl.FindBestTitlesByGenrePerYearService;
import com.h.asefi.imdb_dataset_api.domain.model.BestTitleOfYear;
import com.h.asefi.imdb_dataset_api.domain.repository.TitleQueryRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FindBestTitlesByGenrePerYearServiceTest {

    private final TitleQueryRepository repository = mock(TitleQueryRepository.class);
    private final FindBestTitlesByGenrePerYearService service = new FindBestTitlesByGenrePerYearService(repository);

    @Test
    void normalizesGenreCasingBeforeQuerying() {
        List<BestTitleOfYear> expected = List.of(
                new BestTitleOfYear("tt1375666", "Inception", 2010, 8.8, 2_400_000, 27.6));
        when(repository.findBestTitlesPerYearByGenre(eq("Sci-fi"), anyInt())).thenReturn(expected);

        List<BestTitleOfYear> result = service.execute("SCI-FI", 1);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void rejectsBlankGenre() {
        assertThatThrownBy(() -> service.execute("  ", 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsOutOfRangeTopN() {
        assertThatThrownBy(() -> service.execute("Drama", 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.execute("Drama", 51))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
