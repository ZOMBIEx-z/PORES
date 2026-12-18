package com.pores.airline.service;

import com.pores.airline.dao.AircraftDao;
import com.pores.airline.dao.CharterRequestDao;
import com.pores.airline.domain.Aircraft;
import com.pores.airline.domain.AircraftStatus;
import com.pores.airline.domain.CharterRequest;
import com.pores.airline.domain.CharterStatus;
import com.pores.airline.view.CharterRequestCreate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CharterRequestService {

    private final CharterRequestDao charterRequestDao;
    private final AircraftDao aircraftDao;

    public CharterRequestService(CharterRequestDao charterRequestDao, AircraftDao aircraftDao) {
        this.charterRequestDao = charterRequestDao;
        this.aircraftDao = aircraftDao;
    }

    public List<CharterRequest> findAll() {
        return charterRequestDao.findAll();
    }

    public List<CharterRequest> findByUserId(Long userId) {
        return charterRequestDao.findByUserId(userId);
    }

    public CharterRequest findByIdForUser(Long id, Long currentUserId, boolean isAdmin) {
        CharterRequest req = charterRequestDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка с id=" + id + " не найдена"));
        if (!isAdmin && !req.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Нет доступа к чужой заявке");
        }
        return req;
    }

    @Transactional
    public CharterRequest create(Long userId, CharterRequestCreate request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        Aircraft aircraft = aircraftDao.findById(request.aircraftId()).orElse(null);
        if (aircraft == null) {
            fieldErrors.put("aircraftId", "Выбранный самолёт не найден");
        } else if (aircraft.getStatus() != AircraftStatus.ACTIVE) {
            fieldErrors.put("aircraftId", "Нельзя оформить заявку на самолёт не в эксплуатации (" + aircraft.getStatus() + ")");
        }

        if (request.departureDate().isBefore(LocalDate.now())) {
            fieldErrors.put("departureDate", "Дата вылета не может быть в прошлом");
        }

        String from = request.routeFrom().trim().toUpperCase();
        String to = request.routeTo().trim().toUpperCase();
        if (from.equalsIgnoreCase(to)) {
            fieldErrors.put("routeTo", "Пункт назначения должен отличаться от пункта отправления");
        }

        int passengers = request.passengerCount();
        double cargo = request.cargoTons();

        if (passengers == 0 && cargo <= 0.0) {
            fieldErrors.put("passengerCount", "Укажите количество пассажиров или массу груза больше 0");
        }

        if (aircraft != null) {
            if (passengers > aircraft.getPassengerCapacity()) {
                fieldErrors.put(
                        "passengerCount",
                        "Превышена вместимость борта (максимум: " + aircraft.getPassengerCapacity() + " пасс.)"
                );
            }
            if (cargo > aircraft.getCargoCapacityTons()) {
                fieldErrors.put(
                        "cargoTons",
                        "Превышена грузоподъёмность борта (максимум: " + aircraft.getCargoCapacityTons() + " т)"
                );
            }
        }

        if (!fieldErrors.isEmpty()) {
            throw new FieldValidationException("Ошибка валидации заявки на чартер", fieldErrors);
        }

        String notes = request.notes() != null && !request.notes().isBlank() ? request.notes().trim() : null;

        return charterRequestDao.create(
                userId,
                aircraft.getId(),
                request.departureDate(),
                passengers,
                cargo,
                from,
                to,
                notes,
                CharterStatus.PENDING
        );
    }

    @Transactional
    public CharterRequest cancelByUser(Long id, Long currentUserId, boolean isAdmin) {
        CharterRequest existing = findByIdForUser(id, currentUserId, isAdmin);
        if (existing.getStatus() != CharterStatus.PENDING) {
            throw new BusinessValidationException("Отменить можно только заявку в статусе PENDING");
        }
        charterRequestDao.updateStatus(id, CharterStatus.CANCELLED);
        return charterRequestDao.findById(id).orElseThrow();
    }

    @Transactional
    public CharterRequest updateStatusByAdmin(Long id, CharterStatus nextStatus) {
        CharterRequest existing = charterRequestDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка с id=" + id + " не найдена"));
        if (existing.getStatus() == CharterStatus.CANCELLED) {
            throw new BusinessValidationException("Нельзя изменить статус отменённой пользователем заявки");
        }
        charterRequestDao.updateStatus(id, nextStatus);
        return charterRequestDao.findById(id).orElseThrow();
    }

    @Transactional
    public void delete(Long id) {
        int affected = charterRequestDao.deleteById(id);
        if (affected == 0) {
            throw new ResourceNotFoundException("Заявка с id=" + id + " не найдена");
        }
    }
}
