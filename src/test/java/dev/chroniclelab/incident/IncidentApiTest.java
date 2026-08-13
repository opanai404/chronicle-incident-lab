package dev.chroniclelab.incident;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class IncidentApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void exposesIncidentApisAndMarkdownExport() throws Exception {
        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("INC-2026-0812-CHECKOUT"));

        mockMvc.perform(get("/api/incidents/INC-2026-0812-CHECKOUT/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.confidence").value("high"));

        mockMvc.perform(get("/api/incidents/INC-2026-0812-CHECKOUT/postmortem.md"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("## Recommended Actions")));
    }

    @Test
    void exposesHealthAndNotFoundResponses() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/incidents/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Incident not found: missing"));
    }
}
