package com.pores.airline.service;

import com.pores.airline.dao.AircraftDao;
import com.pores.airline.dao.AircraftModelDao;
import com.pores.airline.dao.AirlineDao;
import com.pores.airline.domain.Aircraft;
import com.pores.airline.domain.AircraftModel;
import com.pores.airline.domain.AircraftStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AircraftService {

    private final AircraftDao aircraftDao;
    private final AirlineDao airlineDao;
    private final AircraftModelDao aircraftModelDao;

    public AircraftService(
            AircraftDao aircraftDao,
            AirlineDao airlineDao,
            AircraftModelDao aircraftModelDao
    ) {
        this.aircraftDao = aircraftDao;
        this.airlineDao = airlineDao;
        this.aircraftModelDao = aircraftModelDao;
    }

    public List<Aircraft> findAll() {
        return aircraftDao.findAll();
    }

    public Aircraft findById(Long id) {
        return aircraftDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft not found: id=" + id));
    }

    public long count() {
        return aircraftDao.count();
    }

    @Transactional
    public Aircraft create(
            Long airlineId,
            Long modelId,
            String registrationNumber,
            int manufactureYear,
            AircraftStatus status,
            int flightHours,
            Integer businessSeats,
            Integer maxPalletCount,
            Boolean shortRunwayCapable
    ) {
        AircraftModel model = validateReferencesAndSubtypeFields(airlineId, modelId, businessSeats);
        return aircraftDao.create(
                airlineId,
                model.getId(),
                registrationNumber.trim().toUpperCase(),
                manufactureYear,
                status,
                flightHours,
                normalizeBusinessSeats(model, businessSeats),
                normalizeMaxPallets(model, maxPalletCount),
                normalizeShortRunway(model, shortRunwayCapable)
        );
    }

    @Transactional
    public Aircraft update(
            Long id,
            Long airlineId,
            Long modelId,
            String registrationNumber,
            int manufactureYear,
            AircraftStatus status,
            int flightHours,
            Integer businessSeats,
            Integer maxPalletCount,
            Boolean shortRunwayCapable
    ) {
        findById(id);
        AircraftModel model = validateReferencesAndSubtypeFields(airlineId, modelId, businessSeats);
        aircraftDao.update(
                id,
                airlineId,
                model.getId(),
                registrationNumber.trim().toUpperCase(),
                manufactureYear,
                status,
                flightHours,
                normalizeBusinessSeats(model, businessSeats),
                normalizeMaxPallets(model, maxPalletCount),
                normalizeShortRunway(model, shortRunwayCapable)
        );
        return findById(id);
    }

    @Transactional
    public void delete(Long id) {
        findById(id);
        aircraftDao.deleteById(id);
    }

    private AircraftModel validateReferencesAndSubtypeFields(Long airlineId, Long modelId, Integer businessSeats) {
        if (!airlineDao.existsById(airlineId)) {
            throw new ResourceNotFoundException("Airline not found: id=" + airlineId);
        }
        AircraftModel model = aircraftModelDao.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft model not found: id=" + modelId));
        if (businessSeats != null && businessSeats > model.getPassengerCapacity()) {
            throw new BusinessValidationException(
                    "Business seats (" + businessSeats + ") cannot exceed model passenger capacity ("
                            + model.getPassengerCapacity() + ")"
            );
        }
        return model;
    }

    private Integer normalizeBusinessSeats(AircraftModel model, Integer businessSeats) {
        return switch (model.getAircraftType()) {
            case PASSENGER -> businessSeats != null ? businessSeats : 0;
            case CARGO, REGIONAL -> null;
        };
    }

    private Integer normalizeMaxPallets(AircraftModel model, Integer maxPalletCount) {
        return switch (model.getAircraftType()) {
            case CARGO -> maxPalletCount != null ? maxPalletCount : 0;
            case PASSENGER, REGIONAL -> null;
        };
    }

    private Boolean normalizeShortRunway(AircraftModel model, Boolean shortRunwayCapable) {
        return switch (model.getAircraftType()) {
            case REGIONAL -> shortRunwayCapable != null ? shortRunwayCapable : Boolean.FALSE;
            case PASSENGER, CARGO -> null;
        };
    }
}
