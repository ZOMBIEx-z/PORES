package com.pores.airline.view;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CharterRequestCreate(
        @NotNull(message = "Выберите самолёт")
        Long aircraftId,

        @NotNull(message = "Укажите дату вылета")
        @FutureOrPresent(message = "Дата вылета не может быть в прошлом")
        LocalDate departureDate,

        @NotNull(message = "Укажите количество пассажиров")
        @Min(value = 0, message = "Количество пассажиров не может быть отрицательным")
        Integer passengerCount,

        @NotNull(message = "Укажите массу груза")
        @DecimalMin(value = "0.0", message = "Масса груза не может быть отрицательной")
        Double cargoTons,

        @NotBlank(message = "Укажите аэропорт отправления")
        @Size(max = 80, message = "Не более 80 символов")
        String routeFrom,

        @NotBlank(message = "Укажите аэропорт назначения")
        @Size(max = 80, message = "Не более 80 символов")
        String routeTo,

        @Size(max = 500, message = "Комментарий не должен превышать 500 символов")
        String notes
) {
}
