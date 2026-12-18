package com.pores.airline.service;

import com.pores.airline.dao.AircraftDao;
import com.pores.airline.dao.AirlineDao;
import com.pores.airline.domain.Aircraft;
import com.pores.airline.domain.AircraftStatus;
import com.pores.airline.domain.Airline;
import com.pores.airline.domain.CargoAircraft;
import com.pores.airline.domain.PassengerAircraft;
import com.pores.airline.view.FleetSummaryView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AirlineFleetServiceUnitTest {

    @Mock
    private AirlineDao airlineDao;

    @Mock
    private AircraftDao aircraftDao;

    @InjectMocks
    private AirlineFleetService airlineFleetService;

    private Airline sampleAirline(long id, String name) {
        return new Airline(id, name, "B2", "Belarus", 1996, "MSQ");
    }

    private PassengerAircraft samplePassenger(long id, long airlineId, AircraftStatus status, int pax, double cargo, int range, double fuel) {
        PassengerAircraft ac = new PassengerAircraft();
        ac.setId(id);
        ac.setAirlineId(airlineId);
        ac.setAirlineName("Belavia");
        ac.setModelId(1L);
        ac.setModelName("Boeing 737-800");
        ac.setManufacturerName("Boeing");
        ac.setRegistrationNumber("EW-" + id);
        ac.setManufactureYear(2020);
        ac.setStatus(status);
        ac.setFlightHours(1000);
        ac.setPassengerCapacity(pax);
        ac.setCargoCapacityTons(cargo);
        ac.setFlightRangeKm(range);
        ac.setFuelConsumptionLph(fuel);
        ac.setCruiseSpeedKmh(840);
        ac.setBusinessSeats(12);
        return ac;
    }

    @Test
    void getFleetSummaryCalculatesTotalsAndActiveOnlyFilter() {
        Airline airline = sampleAirline(1L, "Belavia");
        PassengerAircraft p1 = samplePassenger(1L, 1L, AircraftStatus.ACTIVE, 180, 20.0, 5000, 2500.0);
        CargoAircraft c1 = new CargoAircraft();
        c1.setId(2L);
        c1.setAirlineId(1L);
        c1.setAirlineName("Belavia");
        c1.setModelId(2L);
        c1.setModelName("Boeing 777F");
        c1.setManufacturerName("Boeing");
        c1.setRegistrationNumber("EW-2");
        c1.setManufactureYear(2019);
        c1.setStatus(AircraftStatus.MAINTENANCE);
        c1.setFlightHours(2000);
        c1.setPassengerCapacity(0);
        c1.setCargoCapacityTons(100.0);
        c1.setFlightRangeKm(9000);
        c1.setFuelConsumptionLph(7500.0);
        c1.setCruiseSpeedKmh(890);
        c1.setMaxPalletCount(27);

        when(airlineDao.findById(1L)).thenReturn(Optional.of(airline));
        when(aircraftDao.findByAirlineId(1L, false)).thenReturn(List.of(p1, c1));

        FleetSummaryView full = airlineFleetService.getFleetSummary(1L, false);
        assertEquals(2, full.totalAircraftCount());
        assertEquals(1, full.activeAircraftCount());
        assertEquals(180, full.totalPassengerCapacity());
        assertEquals(120.0, full.totalCargoCapacityTons());

        FleetSummaryView activeOnly = airlineFleetService.getFleetSummary(1L, true);
        assertEquals(1, activeOnly.totalAircraftCount());
        assertEquals(180, activeOnly.totalPassengerCapacity());
        assertEquals(20.0, activeOnly.totalCargoCapacityTons());
    }

    @Test
    void findByFuelConsumptionRangeValidatesBounds() {
        when(airlineDao.findById(1L)).thenReturn(Optional.of(sampleAirline(1L, "Belavia")));

        assertThrows(
                BusinessValidationException.class,
                () -> airlineFleetService.findByFuelConsumptionRange(1L, -10.0, 2000.0, null)
        );
        assertThrows(
                BusinessValidationException.class,
                () -> airlineFleetService.findByFuelConsumptionRange(1L, 3000.0, 1000.0, null)
        );
    }

    @Test
    void changeStatusRejectsRetiredToActiveDirectly() {
        Aircraft retired = samplePassenger(5L, 1L, AircraftStatus.RETIRED, 150, 15.0, 4000, 2200.0);
        when(aircraftDao.findById(5L)).thenReturn(Optional.of(retired));

        assertThrows(
                BusinessValidationException.class,
                () -> airlineFleetService.changeStatus(5L, AircraftStatus.ACTIVE)
        );
    }

    @Test
    void transferToAirlineChecksRetiredAndSameAirline() {
        Aircraft retired = samplePassenger(6L, 1L, AircraftStatus.RETIRED, 150, 15.0, 4000, 2200.0);
        when(aircraftDao.findById(6L)).thenReturn(Optional.of(retired));
        when(airlineDao.findById(2L)).thenReturn(Optional.of(sampleAirline(2L, "Lufthansa")));

        assertThrows(BusinessValidationException.class, () -> airlineFleetService.transferToAirline(6L, 2L));

        Aircraft active = samplePassenger(7L, 1L, AircraftStatus.ACTIVE, 150, 15.0, 4000, 2200.0);
        when(aircraftDao.findById(7L)).thenReturn(Optional.of(active));
        when(airlineDao.findById(1L)).thenReturn(Optional.of(sampleAirline(1L, "Belavia")));

        assertThrows(BusinessValidationException.class, () -> airlineFleetService.transferToAirline(7L, 1L));

        Aircraft transferred = airlineFleetService.transferToAirline(7L, 2L);
        verify(aircraftDao).transferToAirline(7L, 2L);
        assertEquals(7L, transferred.getId());
    }
}
