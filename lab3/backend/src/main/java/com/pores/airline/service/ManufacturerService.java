package com.pores.airline.service;

import com.pores.airline.dao.ManufacturerDao;
import com.pores.airline.domain.Manufacturer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ManufacturerService {

    private final ManufacturerDao manufacturerDao;

    public ManufacturerService(ManufacturerDao manufacturerDao) {
        this.manufacturerDao = manufacturerDao;
    }

    public List<Manufacturer> findAll() {
        return manufacturerDao.findAll();
    }

    public Manufacturer findById(Long id) {
        return manufacturerDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Manufacturer not found: id=" + id));
    }

    public long count() {
        return manufacturerDao.count();
    }

    @Transactional
    public Manufacturer create(Manufacturer manufacturer) {
        return manufacturerDao.create(manufacturer);
    }

    @Transactional
    public Manufacturer update(Long id, Manufacturer manufacturer) {
        findById(id);
        manufacturer.setId(id);
        manufacturerDao.update(manufacturer);
        return findById(id);
    }

    @Transactional
    public void delete(Long id) {
        findById(id);
        manufacturerDao.deleteById(id);
    }
}
