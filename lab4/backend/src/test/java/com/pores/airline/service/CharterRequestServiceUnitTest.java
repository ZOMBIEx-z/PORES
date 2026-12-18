package com.pores.airline.service;

import com.pores.airline.dao.AircraftDao;
import com.pores.airline.dao.CharterRequestDao;
import com.pores.airline.domain.AircraftStatus;
import com.pores.airline.domain.CharterRequest;
import com.pores.airline.domain.CharterStatus;
import com.pores.airline.domain.PassengerAircraft;
import com.pores.airline.view.CharterRequestCreate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CharterRequestServiceUnitTest {

    @Mock
    private CharterRequestDao charterRequestDao;

    @Mock
    private AircraftDao aircraftDao;

    @InjectMocks
    private CharterRequestService charterRequestService;

    private PassengerAircraft activeAircraft(long id, int pax, double cargo) {
        PassengerAircraft ac = new PassengerAircraft();
        ac.setId(id);
        ac.setStatus(AircraftStatus.ACTIVE);
        ac.setPassengerCapacity(pax);
        ac.setCargoCapacityTons(cargo);
        return ac;
    }

    @Test
    void createPersistsPendingCharterWhenValid() {
        LocalDate depDate = LocalDate.now().plusDays(10);
        CharterRequestCreate dto = new CharterRequestCreate(1L, depDate, 100, 2.0, "msq", "ist", " VIP ");
        CharterRequest saved = new CharterRequest();
        saved.setId(5L);
        saved.setStatus(CharterStatus.PENDING);

        when(aircraftDao.findById(1L)).thenReturn(Optional.of(activeAircraft(1L, 189, 20.5)));
        when(charterRequestDao.create(
                eq(2L), eq(1L), eq(depDate), eq(100), eq(2.0), eq("MSQ"), eq("IST"), eq("VIP"), eq(CharterStatus.PENDING)
        )).thenReturn(saved);

        CharterRequest result = charterRequestService.create(2L, dto);

        assertEquals(5L, result.getId());
        assertEquals(CharterStatus.PENDING, result.getStatus());
        verify(charterRequestDao).create(2L, 1L, depDate, 100, 2.0, "MSQ", "IST", "VIP", CharterStatus.PENDING);
    }

    @Test
    void createRejectsPastDateExcessCapacityAndSameRoute() {
        CharterRequestCreate dto = new CharterRequestCreate(
                1L, LocalDate.now().minusDays(1), 500, 99.0, "MSQ", "MSQ", null
        );
        when(aircraftDao.findById(1L)).thenReturn(Optional.of(activeAircraft(1L, 180, 15.0)));

        FieldValidationException ex = assertThrows(
                FieldValidationException.class,
                () -> charterRequestService.create(2L, dto)
        );

        assertTrue(ex.getFieldErrors().containsKey("departureDate"));
        assertTrue(ex.getFieldErrors().containsKey("passengerCount"));
        assertTrue(ex.getFieldErrors().containsKey("cargoTons"));
        assertTrue(ex.getFieldErrors().containsKey("routeTo"));
        verify(charterRequestDao, never()).create(any(), any(), any(), anyInt(), anyDouble(), any(), any(), any(), any());
    }

    @Test
    void createRejectsInactiveAircraftAndEmptyLoad() {
        PassengerAircraft maintenance = activeAircraft(3L, 100, 10.0);
        maintenance.setStatus(AircraftStatus.MAINTENANCE);
        when(aircraftDao.findById(3L)).thenReturn(Optional.of(maintenance));

        CharterRequestCreate dto = new CharterRequestCreate(
                3L, LocalDate.now().plusDays(3), 0, 0.0, "MSQ", "FRA", null
        );

        FieldValidationException ex = assertThrows(
                FieldValidationException.class,
                () -> charterRequestService.create(2L, dto)
        );

        assertTrue(ex.getFieldErrors().containsKey("aircraftId"));
        assertTrue(ex.getFieldErrors().containsKey("passengerCount"));
    }

    @Test
    void findByIdForUserDeniesAccessToAnotherUsersCharter() {
        CharterRequest existing = new CharterRequest();
        existing.setId(7L);
        existing.setUserId(99L);
        when(charterRequestDao.findById(7L)).thenReturn(Optional.of(existing));

        assertThrows(AccessDeniedException.class, () -> charterRequestService.findByIdForUser(7L, 2L, false));
        assertEquals(existing, charterRequestService.findByIdForUser(7L, 2L, true));
    }

    @Test
    void cancelByUserOnlyAllowedForPendingStatus() {
        CharterRequest approved = new CharterRequest();
        approved.setId(8L);
        approved.setUserId(2L);
        approved.setStatus(CharterStatus.APPROVED);
        when(charterRequestDao.findById(8L)).thenReturn(Optional.of(approved));

        assertThrows(BusinessValidationException.class, () -> charterRequestService.cancelByUser(8L, 2L, false));
        verify(charterRequestDao, never()).updateStatus(any(), any());
    }

    @Test
    void updateStatusByAdminRejectsChangesToCancelledCharter() {
        CharterRequest cancelled = new CharterRequest();
        cancelled.setId(9L);
        cancelled.setStatus(CharterStatus.CANCELLED);
        when(charterRequestDao.findById(9L)).thenReturn(Optional.of(cancelled));

        assertThrows(
                BusinessValidationException.class,
                () -> charterRequestService.updateStatusByAdmin(9L, CharterStatus.APPROVED)
        );
        verify(charterRequestDao, never()).updateStatus(any(), any());
    }
}
