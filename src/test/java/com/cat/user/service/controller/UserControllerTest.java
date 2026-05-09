package com.cat.user.service.controller;

import com.cat.user.service.dto.response.UserResponse;
import com.cat.user.service.exceptions.UserAlreadyExistsException;
import com.cat.user.service.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    // US1 — Register New User (happy path)

    @Test
    void registerUser_withValidBody_returns201WithUserResponse() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"))
                .nombre("Juan")
                .apellido("Pérez")
                .direccion("Calle Falsa 123")
                .telefono("3001234567")
                .correo("juan@example.com")
                .build();

        when(userService.registerUser(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre":    "Juan",
                                  "apellido":  "Pérez",
                                  "direccion": "Calle Falsa 123",
                                  "telefono":  "3001234567",
                                  "correo":    "juan@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("550e8400-e29b-41d4-a716-446655440000"))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.apellido").value("Pérez"))
                .andExpect(jsonPath("$.direccion").value("Calle Falsa 123"))
                .andExpect(jsonPath("$.telefono").value("3001234567"))
                .andExpect(jsonPath("$.correo").value("juan@example.com"));
    }

    // US3 — Reject Incomplete Registration Data

    @Test
    void registerUser_missingNombre_returns400WithNombreFieldError() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "apellido":  "Pérez",
                                  "direccion": "Calle Falsa 123",
                                  "telefono":  "3001234567",
                                  "correo":    "juan@example.com"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("nombre"))
                .andExpect(jsonPath("$.errors[0].message").value("nombre es obligatorio"));
    }

    @Test
    void registerUser_allFieldsMissing_returns400WithFiveFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(5));
    }

    @Test
    void registerUser_invalidCorreoFormat_returns400WithCorreoFieldError() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre":    "Ana",
                                  "apellido":  "García",
                                  "direccion": "Av. Siempre Viva 742",
                                  "telefono":  "3109876543",
                                  "correo":    "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("correo"))
                .andExpect(jsonPath("$.errors[0].message")
                        .value("correo debe ser una dirección de correo válida"));
    }

    @Test
    void registerUser_malformedBody_returns400WithBodyFieldError() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("body"))
                .andExpect(jsonPath("$.errors[0].message")
                        .value("request body is missing or malformed"));
    }

    // US2 — Reject Duplicate Email

    @Test
    void registerUser_duplicateCorreo_returns400WithUsuarioExistente() throws Exception {
        when(userService.registerUser(any()))
                .thenThrow(new UserAlreadyExistsException("juan@example.com"));

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre":    "Juan",
                                  "apellido":  "Pérez",
                                  "direccion": "Calle Falsa 123",
                                  "telefono":  "3001234567",
                                  "correo":    "juan@example.com"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("correo"))
                .andExpect(jsonPath("$.errors[0].message").value("usuario existente"));
    }
}
