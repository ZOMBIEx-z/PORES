package com.pores.airline.service;

import com.pores.airline.dao.UserDao;
import com.pores.airline.domain.UserAccount;
import com.pores.airline.view.RegisterRequest;
import com.pores.airline.view.UserView;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserAccount register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();
        String fullName = request.fullName().trim();

        Map<String, String> fieldErrors = new LinkedHashMap<>();

        if (userDao.existsByUsername(username)) {
            fieldErrors.put("username", "Пользователь с таким логином уже существует");
        }
        if (userDao.existsByEmail(email)) {
            fieldErrors.put("email", "Пользователь с таким email уже зарегистрирован");
        }
        if (!request.password().equals(request.confirmPassword())) {
            fieldErrors.put("confirmPassword", "Пароли не совпадают");
        }

        if (!fieldErrors.isEmpty()) {
            throw new FieldValidationException("Ошибка валидации при регистрации", fieldErrors);
        }

        String hash = passwordEncoder.encode(request.password());
        return userDao.createWithRoles(username, email, fullName, hash, List.of("ROLE_USER"));
    }

    public List<UserView> findAllUsers() {
        return userDao.findAll().stream()
                .map(u -> new UserView(u.getId(), u.getUsername(), u.getEmail(), u.getFullName(), u.getRoles(), u.getCreatedAt()))
                .toList();
    }
}
