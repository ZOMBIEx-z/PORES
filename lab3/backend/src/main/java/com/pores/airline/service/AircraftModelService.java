package com.pores.airline.service;

import com.pores.airline.dao.AircraftModelDao;
import com.pores.airline.dao.ManufacturerDao;
import com.pores.airline.domain.AircraftModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AircraftModelService {

    private final AircraftModelDao aircraftModelDao;
    private final ManufacturerDao manufacturerDao;

    public AircraftModelService(AircraftModelDao aircraftModelDao, ManufacturerDao manufacturerDao) {
        this.aircraftModelDao = aircraftModelDao;
        this.manufacturerDao = manufacturerDao;
    }

    public List<AircraftModel> findAll() {
        return aircraftModelDao.findAll();
    }

    public AircraftModel findById(Long id) {
        return aircraftModelDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft model not found: id=" + id));
    }

    public long count() {
        return aircraftModelDao.count();
    }

    @Transactional
    public AircraftModel create(AircraftModel model) {
        ensureManufacturerExists(model.getManufacturerId());
        return aircraftModelDao.create(model);
    }

    @Transactional
    public AircraftModel update(Long id, AircraftModel model) {
        findById(id);
        ensureManufacturerExists(model.getManufacturerId());
        model.setId(id);
        aircraftModelDao.update(model);
        return findById(id);
    }

    @Transactional
    public void delete(Long id) {
        findById(id);
        aircraftModelDao.deleteById(id);
    }

    private void ensureManufacturerExists(Long manufacturerId) {
        if (!manufacturerDao.existsById(manufacturerId)) {
            throw new ResourceNotFoundException("Manufacturer not found: id=" + manufacturerId);
        }
    }
}
