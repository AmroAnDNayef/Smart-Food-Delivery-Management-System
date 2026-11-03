package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fooddelivery.domain.Role;
import com.fooddelivery.domain.User;
import com.fooddelivery.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthServiceTest {
    private AuthService service;
    private User customer;
    private User manager;

    @BeforeEach
    void setUp() {
        UserRepository repo = new UserRepository();
        customer = new User("sara", "1234", Role.CUSTOMER);
        manager = new User("admin", "admin123", Role.MANAGER);
        repo.save(customer);
        repo.save(manager);
        service = new AuthService(repo);
    }

    @Test
    void validCustomerCredentialsLoginSuccess() {
        assertEquals(customer, service.login("sara", "1234"));
    }

    @Test
    void validManagerCredentialsLoginSuccess() {
        assertEquals(manager, service.login("admin", "admin123"));
    }

    @Test
    void wrongPasswordShowsErrorMessage() {
        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> service.login("sara", "wrong"));
        assertEquals("Invalid username or password", ex.getMessage());
    }

    @Test
    void unknownUserShowsErrorMessage() {
        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> service.login("nobody", "1234"));
        assertEquals("Invalid username or password", ex.getMessage());
    }

    @Test
    void nullCredentialsAreRejected() {
        assertThrows(AuthenticationException.class, () -> service.login(null, null));
    }
}