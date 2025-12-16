package com.elgendy.rag.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = WebEnvironment.MOCK)
class ChatSessionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String API_KEY = "test-key";

    @Test
    void healthEndpointAccessibleWithoutApiKey() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpointRequiresApiKey() throws Exception {
        mockMvc.perform(get("/api/v1/sessions")
                        .param("userId", "u1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void canCreateSessionWithApiKey() throws Exception {
        String body = """
                {"userId":"user-it","title":"Integration test session"}
                """;

        mockMvc.perform(post("/api/v1/sessions")
                        .header("X-API-KEY", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }
}


