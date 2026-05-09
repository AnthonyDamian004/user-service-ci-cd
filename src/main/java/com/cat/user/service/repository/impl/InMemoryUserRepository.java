package com.cat.user.service.repository.impl;

import com.cat.user.service.domain.User;
import com.cat.user.service.repository.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryUserRepository implements UserRepository {

    private final ConcurrentHashMap<UUID, User> store = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, UUID> correoIndex = new ConcurrentHashMap<>();

    @Override
    public User save(User user) {
        store.put(user.getId(), user);
        correoIndex.put(user.getCorreo(), user.getId());
        return user;
    }

    @Override
    public boolean existsByCorreo(String correo) {
        return correoIndex.containsKey(correo);
    }
}
