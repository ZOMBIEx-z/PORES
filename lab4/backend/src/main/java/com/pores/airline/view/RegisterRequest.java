package com.pores.airline.view;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Логин обязателен")
        @Size(min = 3, max = 60, message = "Логин должен содержать от 3 до 60 символов")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Логин может содержать только латинские буквы, цифры и . _ -")
        String username,

        @NotBlank(message = "Email обязателен")
        @Email(message = "Некорректный формат email")
        @Size(max = 120, message = "Email не должен превышать 120 символов")
        String email,

        @NotBlank(message = "Имя обязательно")
        @Size(min = 2, max = 120, message = "Имя должно содержать от 2 до 120 символов")
        String fullName,

        @NotBlank(message = "Пароль обязателен")
        @Size(min = 6, max = 100, message = "Пароль должен содержать минимум 6 символов")
        String password,

        @NotBlank(message = "Подтвердите пароль")
        String confirmPassword
) {
}
