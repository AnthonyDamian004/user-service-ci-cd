package com.cat.user.service.service.impl;

import com.cat.user.service.domain.User;
import com.cat.user.service.dto.request.CreateUserRequest;
import com.cat.user.service.dto.response.UserResponse;
import com.cat.user.service.exceptions.UserAlreadyExistsException;
import com.cat.user.service.repository.UserRepository;
import com.cat.user.service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponse registerUser(CreateUserRequest request) {
        if (userRepository.existsByCorreo(request.getCorreo())) {
            throw new UserAlreadyExistsException(request.getCorreo());
        }

        User user = User.builder()
                .id(UUID.randomUUID())
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .direccion(request.getDireccion())
                .telefono(request.getTelefono())
                .correo(request.getCorreo())
                .build();

        userRepository.save(user);

        return UserResponse.builder()
                .id(user.getId())
                .nombre(user.getNombre())
                .apellido(user.getApellido())
                .direccion(user.getDireccion())
                .telefono(user.getTelefono())
                .correo(user.getCorreo())
                .build();
    }
}
