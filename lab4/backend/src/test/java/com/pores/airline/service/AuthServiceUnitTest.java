package com.pores.airline.service;

import com.pores.airline.dao.UserDao;
import com.pores.airline.domain.UserAccount;
import com.pores.airline.view.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceUnitTest {

    @Mock
    private UserDao userDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerEncodesPasswordAndAssignsUserRole() {
        RegisterRequest request = new RegisterRequest(
                "newuser",
                "NewUser@Example.com",
                "New User",
                "secret123",
                "secret123"
        );
        UserAccount created = new UserAccount(
                10L, "newuser", "newuser@example.com", "New User",
                "$2a$10$hashed", true, LocalDateTime.now(), List.of("ROLE_USER")
        );

        when(userDao.existsByUsername("newuser")).thenReturn(false);
        when(userDao.existsByEmail("newuser@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$10$hashed");
        when(userDao.createWithRoles(
                eq("newuser"),
                eq("newuser@example.com"),
                eq("New User"),
                eq("$2a$10$hashed"),
                eq(List.of("ROLE_USER"))
        )).thenReturn(created);

        UserAccount result = authService.register(request);

        assertEquals(10L, result.getId());
        assertEquals("newuser@example.com", result.getEmail());
        assertEquals("$2a$10$hashed", result.getPasswordHash());
        verify(passwordEncoder).encode("secret123");
        verify(userDao).createWithRoles(
                "newuser", "newuser@example.com", "New User", "$2a$10$hashed", List.of("ROLE_USER")
        );
    }

    @Test
    void registerRejectsDuplicateUsernameEmailAndPasswordMismatch() {
        RegisterRequest request = new RegisterRequest(
                "existing",
                "existing@example.com",
                "Test User",
                "secret123",
                "different"
        );

        when(userDao.existsByUsername("existing")).thenReturn(true);
        when(userDao.existsByEmail("existing@example.com")).thenReturn(true);

        FieldValidationException ex = assertThrows(FieldValidationException.class, () -> authService.register(request));

        assertTrue(ex.getFieldErrors().containsKey("username"));
        assertTrue(ex.getFieldErrors().containsKey("email"));
        assertTrue(ex.getFieldErrors().containsKey("confirmPassword"));
        verify(userDao, never()).createWithRoles(eq("existing"), eq("existing@example.com"), eq("Test User"), eq(""), eq(List.of()));
    }
}
