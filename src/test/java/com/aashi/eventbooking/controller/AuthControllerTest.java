
package com.aashi.eventbooking.controller;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;

import com.aashi.eventbooking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;

import org.springframework.transaction.annotation.Transactional;


import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import org.springframework.beans.factory.annotation.Autowired;
import com.aashi.eventbooking.security.JwtService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import com.aashi.eventbooking.security.JwtService;


@Transactional
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

@Autowired
private UserRepository userRepository;

@Autowired
private JwtService jwtService;

    @Test
    void shouldRegisterNewUserSuccessfully() throws Exception {

       String email = "aashi-" + UUID.randomUUID() + "@example.com";

String request = """
        {
            "name": "Aashi",
            "email": "%s",
            "password": "Password123"
        }
        """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Aashi"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

@Test
void shouldRejectDuplicateEmail() throws Exception {

    String request = """
            {
                "name": "Aashi",
                "email": "duplicate@example.com",
                "password": "Password123"
            }
            """;

    mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request))
            .andExpect(status().isCreated());

    mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request))
            .andExpect(status().isConflict());
}

@Test
void shouldRejectInvalidEmail() throws Exception {

    String request = """
            {
                "name": "Aashi",
                "email": "invalid-email",
                "password": "Password123"
            }
            """;

    mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request))
            .andExpect(status().isBadRequest());
}

@Test
void shouldRejectShortPassword() throws Exception {

    String request = """
            {
                "name": "Aashi",
                "email": "shortpass@example.com",
                "password": "123"
            }
            """;

    mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request))
            .andExpect(status().isBadRequest());
}

@BeforeEach
void cleanTestData() {
    userRepository.deleteByEmail("duplicate@example.com");
}


@Test
void shouldLoginWithValidCredentials() throws Exception {
    String email = "login-" + UUID.randomUUID() + "@example.com";

    String registerRequest = """
            {
                "name": "Aashi",
                "email": "%s",
                "password": "Password123"
            }
            """.formatted(email);

    mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(registerRequest))
            .andExpect(status().isCreated());

    String loginRequest = """
            {
                "email": "%s",
                "password": "Password123"
            }
            """.formatted(email);

    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(loginRequest))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").exists())
            .andExpect(jsonPath("$.tokenType").value("Bearer"));
}

@Test
void shouldRejectLoginWithWrongPassword() throws Exception {
    String email = "wrong-password-" + UUID.randomUUID() + "@example.com";

    String registerRequest = """
            {
                "name": "Aashi",
                "email": "%s",
                "password": "Password123"
            }
            """.formatted(email);

    mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(registerRequest))
            .andExpect(status().isCreated());

    String loginRequest = """
            {
                "email": "%s",
                "password": "WrongPassword123"
            }
            """.formatted(email);

    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(loginRequest))
            .andExpect(status().isUnauthorized());
}


@Test
void shouldRejectRequestWithoutToken() throws Exception {
    mockMvc.perform(get("/api/events"))
            .andExpect(status().isUnauthorized());
}

@Test
void shouldRejectRequestWithInvalidToken() throws Exception {
    mockMvc.perform(get("/api/events")
            .header("Authorization", "Bearer invalid.token.here"))
            .andExpect(status().isUnauthorized());
}

@Test
void shouldAllowRequestWithValidToken() throws Exception {
    String token = jwtService.generateToken(
            "test@example.com", "USER"
    );

    mockMvc.perform(get("/api/events")
            .header("Authorization", "Bearer " + token))
            .andExpect(status().isNotFound());
}

}
