package com.pores.airline.view;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Введите логин или email")
        String username,

        @NotBlank(message = "Введите пароль")
        String password
) {
}
