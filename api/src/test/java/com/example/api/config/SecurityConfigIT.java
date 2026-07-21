package com.example.api.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SecurityConfigIT.ProbeController.class)
@Import({SecurityConfig.class, SecurityConfigIT.ProbeController.class})
@DisplayName("SecurityConfig")
class SecurityConfigIT {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    @DisplayName("allows authentication routes without a token")
    void allowsAuthenticationRoutes() throws Exception {
        mockMvc.perform(get("/api/v1/auth/probe"))
                .andExpect(status().isOk())
                .andExpect(content().string("public"));
    }

    @Test
    @DisplayName("rejects anonymous access to protected routes")
    void rejectsAnonymousAccess() throws Exception {
        mockMvc.perform(get("/protected"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("allows protected routes with an authenticated JWT")
    void allowsAuthenticatedAccess() throws Exception {
        mockMvc.perform(get("/protected").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(content().string("protected"));
    }

    @RestController
    public static class ProbeController {
        @GetMapping("/api/v1/auth/probe")
        public String publicRoute() {
            return "public";
        }

        @GetMapping("/protected")
        public String protectedRoute() {
            return "protected";
        }
    }
}
