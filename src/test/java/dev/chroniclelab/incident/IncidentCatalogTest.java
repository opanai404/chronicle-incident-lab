package dev.chroniclelab.incident;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.json.JsonMapper;

class IncidentCatalogTest {

    @Test
    void loadsSeedIncidentsFromSampleData() throws Exception {
        IncidentCatalog catalog = new IncidentCatalog(
                JsonMapper.shared(),
                new ClassPathResource("sample-data/incidents.json")
        );

        assertThat(catalog.count()).isEqualTo(2);
        assertThat(catalog.list())
                .extracting(IncidentListItem::id)
                .containsExactly("INC-2026-0812-CHECKOUT", "INC-2026-0730-SEARCH");
    }
}
