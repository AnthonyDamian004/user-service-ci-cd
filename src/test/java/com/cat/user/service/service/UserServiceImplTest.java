package com.cat.user.service.service;

import com.cat.user.service.domain.User;
import com.cat.user.service.dto.request.CreateUserRequest;
import com.cat.user.service.dto.response.UserResponse;
import com.cat.user.service.exceptions.UserAlreadyExistsException;
import com.cat.user.service.repository.UserRepository;
import com.cat.user.service.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private CreateUserRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new CreateUserRequest(
                "Juan", "Pérez", "Calle Falsa 123", "3001234567", "juan@example.com"
        );
    }

    // US1 — Register New User

    @Test
    void registerUser_withValidRequest_savesUserAndReturnsResponse() {
        when(userRepository.existsByCorreo("juan@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = userService.registerUser(validRequest);

        assertThat(response.getId()).isNotNull();
        assertThat(response.getNombre()).isEqualTo("Juan");
        assertThat(response.getApellido()).isEqualTo("Pérez");
        assertThat(response.getDireccion()).isEqualTo("Calle Falsa 123");
        assertThat(response.getTelefono()).isEqualTo("3001234567");
        assertThat(response.getCorreo()).isEqualTo("juan@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerUser_generatesUniqueUuidPerRequest() {
        when(userRepository.existsByCorreo(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateUserRequest second = new CreateUserRequest(
                "Ana", "García", "Av. Siempre Viva 742", "3009876543", "ana@example.com"
        );

        UserResponse first = userService.registerUser(validRequest);
        UserResponse secondResp = userService.registerUser(second);

        assertThat(first.getId()).isNotEqualTo(secondResp.getId());
    }

    // US2 — Reject Duplicate Email

    @Test
    void registerUser_withDuplicateCorreo_throwsUserAlreadyExistsException() {
        when(userRepository.existsByCorreo("juan@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.registerUser(validRequest))
                .isInstanceOf(UserAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }
}
