package com.fooddelivery.service;

import com.fooddelivery.domain.User;
import com.fooddelivery.repository.UserRepository;

/** Handles login for customers and managers. */
public class AuthService {
    static final String INVALID_MESSAGE = "Invalid username or password";

    private final UserRepository repository;

    public AuthService(UserRepository repository) {
        this.repository = repository;
    }

    /**
     * Logs a user in.
     *
     * @return the authenticated user
     * @throws AuthenticationException if the credentials are invalid
     */
    public User login(String username, String password) {
        if (username == null || password == null) {
            throw new AuthenticationException(INVALID_MESSAGE);
        }
        User user = repository.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException(INVALID_MESSAGE));
        if (!user.getPassword().equals(password)) {
            throw new AuthenticationException(INVALID_MESSAGE);
        }
        return user;
    }
}