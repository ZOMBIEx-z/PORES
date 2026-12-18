package com.pores.airline.view;

import java.time.LocalDateTime;
import java.util.List;

public record UserView(
        Long id,
        String username,
        String email,
        String fullName,
        List<String> roles,
        LocalDateTime createdAt
) {
}
