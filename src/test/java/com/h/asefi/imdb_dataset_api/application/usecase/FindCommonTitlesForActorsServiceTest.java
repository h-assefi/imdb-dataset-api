package com.h.asefi.imdb_dataset_api.application.usecase;

import com.h.asefi.imdb_dataset_api.application.usecase.impl.FindCommonTitlesForActorsService;
import com.h.asefi.imdb_dataset_api.domain.model.CommonTitle;
import com.h.asefi.imdb_dataset_api.domain.repository.TitleQueryRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FindCommonTitlesForActorsServiceTest {

    private final TitleQueryRepository repository = mock(TitleQueryRepository.class);
    private final FindCommonTitlesForActorsService service = new FindCommonTitlesForActorsService(repository);

    @Test
    void delegatesToRepositoryWhenInputIsValid() {
        List<CommonTitle> expected = List.of(new CommonTitle("tt0120338", "Titanic", 1997));
        when(repository.findCommonTitlesForActors("nm0000138", "nm0000701")).thenReturn(expected);

        List<CommonTitle> result = service.execute("nm0000138", "nm0000701");

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void rejectsBlankActorIds() {
        assertThatThrownBy(() -> service.execute("", "nm0000701"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsIdenticalActorIds() {
        assertThatThrownBy(() -> service.execute("nm0000138", "nm0000138"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
