package com.sample.app.controller;

import com.sample.app.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for public endpoints.
 */
@DisplayName("Public Endpoints Integration Tests")
class PublicEndpointIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("Should access health endpoint without authentication")
    void shouldAccessHealthEndpointWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/public/health")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("sample-security-application"))
                .andExpect(jsonPath("$.version").exists());
    }

    @Test
    @DisplayName("Should return 401 when accessing protected endpoint without token")
    void shouldReturn401WhenAccessingProtectedEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/user/me")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
