package com.cat.user.service.config;

import com.cat.user.service.dto.request.CreateUserRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoggingAspectTest {

    @Test
    void createUserRequest_toMaskedString_masksTelefonoAndCorreo() {
        CreateUserRequest request = new CreateUserRequest(
                "Juan", "Pérez", "Calle Falsa 123", "3001234567", "juan@example.com"
        );

        String masked = request.toMaskedString();

        assertThat(masked).contains("Juan");
        assertThat(masked).contains("Pérez");
        assertThat(masked).contains("Calle Falsa 123");
        assertThat(masked).doesNotContain("3001234567");
        assertThat(masked).doesNotContain("juan@example.com");
        assertThat(masked).contains("***");
    }

    @Test
    void createUserRequest_toMaskedString_containsMaskedMarkerForBothPiiFields() {
        CreateUserRequest request = new CreateUserRequest(
                "Ana", "García", "Av. 1", "555-0000", "ana@secret.com"
        );

        String masked = request.toMaskedString();

        long maskedCount = masked.chars()
                .filter(c -> masked.indexOf("***") >= 0)
                .count();

        assertThat(masked).contains("telefono='***'");
        assertThat(masked).contains("correo='***'");
    }
}
