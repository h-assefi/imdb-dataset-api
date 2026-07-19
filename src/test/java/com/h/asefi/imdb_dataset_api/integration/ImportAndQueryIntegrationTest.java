package com.h.asefi.imdb_dataset_api.integration;

import com.h.asefi.imdb_dataset_api.application.usecase.ImportDatasetUseCase;
import com.h.asefi.imdb_dataset_api.domain.model.ImportSummary;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = "spring.datasource.url=jdbc:h2:mem:imdb-it;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class ImportAndQueryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ImportDatasetUseCase importDatasetUseCase;

    @BeforeAll
    static void setUp() {
    }

    private void ensureSampleDataImported()  {
        ImportSummary current = importDatasetUseCase.lastImportStatus();
        if (!"COMPLETED".equals(current.status())) {
            importDatasetUseCase.importSampleDataset();
            await().atMost(30, TimeUnit.SECONDS)
                    .until(() -> "COMPLETED".equals(importDatasetUseCase.lastImportStatus().status()));
        }
    }

    @Test
    void importThenSameDirectorWriterAliveExcludesDeceasedPeople() throws Exception {
        ensureSampleDataImported();

        mockMvc.perform(get("/api/titles/same-director-writer-alive").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", greaterThan(0)))
                .andExpect(jsonPath("$.content[?(@.tconst == 'tt1375666')]").exists())
                .andExpect(jsonPath("$.content[?(@.tconst == 'tt0081505')]").doesNotExist());
    }

    @Test
    void commonTitlesForTwoActorsReturnsSharedFilmography() throws Exception {
        ensureSampleDataImported();

        // DiCaprio (nm0000138) and Winslet (nm0000701) both appear in Titanic and Revolutionary Road.
        mockMvc.perform(get("/api/actors/common-titles")
                        .param("actor1", "nm0000138")
                        .param("actor2", "nm0000701"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.tconst == 'tt0120338')]").exists())
                .andExpect(jsonPath("$[?(@.tconst == 'tt0783233')]").exists());
    }

    @Test
    void requestCounterIncreasesAcrossCalls() throws Exception {
        long before = readCount();
        mockMvc.perform(get("/api/stats/requests")).andExpect(status().isOk());
        long after = readCount();

        org.assertj.core.api.Assertions.assertThat(after).isGreaterThan(before);
    }

    private long readCount() throws Exception {
        String body = mockMvc.perform(get("/api/stats/requests"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        com.fasterxml.jackson.databind.JsonNode node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(body);
        return node.get("requestsSinceLastStartup").asLong();
    }

    @Test
    void importSampleEndpointTriggersAsyncImport() throws Exception {
        mockMvc.perform(post("/api/import/sample"))
                .andExpect(status().isAccepted());

        await().atMost(30, TimeUnit.SECONDS)
                .until(() -> "COMPLETED".equals(importDatasetUseCase.lastImportStatus().status()));

        mockMvc.perform(get("/api/import/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }
}
