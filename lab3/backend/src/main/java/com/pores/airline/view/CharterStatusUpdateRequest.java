package com.pores.airline.view;

import com.pores.airline.domain.CharterStatus;
import jakarta.validation.constraints.NotNull;

public record CharterStatusUpdateRequest(
        @NotNull(message = "Укажите новый статус")
        CharterStatus status
) {
}
