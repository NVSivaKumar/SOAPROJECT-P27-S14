package com.resolvenow.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolvenow.auth.dto.AuthRequest;
import com.resolvenow.auth.dto.AuthResponse;
import com.resolvenow.auth.dto.RegisterRequest;
import com.resolvenow.auth.entity.Role;
import com.resolvenow.auth.security.SecurityConfig;
import com.resolvenow.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Test
    void health_returnsUpWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/auth/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("UP"));
    }

    @Test
    void register_returns200WithToken() throws Exception {
        RegisterRequest req = new RegisterRequest("Alice", "alice@example.com", "pass123", Role.CUSTOMER);
        AuthResponse resp = AuthResponse.builder()
                .token("jwt-abc")
                .user(AuthResponse.UserDto.builder()
                        .id(1L).name("Alice").email("alice@example.com").role(Role.CUSTOMER).build())
                .build();

        when(authService.register(any())).thenReturn(resp);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-abc"))
                .andExpect(jsonPath("$.user.email").value("alice@example.com"));
    }

    @Test
    void login_returns200WithToken() throws Exception {
        AuthRequest req = new AuthRequest("alice@example.com", "pass123");
        AuthResponse resp = AuthResponse.builder()
                .token("jwt-login")
                .user(AuthResponse.UserDto.builder()
                        .id(1L).name("Alice").email("alice@example.com").role(Role.CUSTOMER).build())
                .build();

        when(authService.login(any())).thenReturn(resp);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-login"));
    }
}
