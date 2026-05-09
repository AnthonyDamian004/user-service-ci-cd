package com.cat.user.service.repository;

import com.cat.user.service.domain.User;

public interface UserRepository {
    User save(User user);
    boolean existsByCorreo(String correo);
}
