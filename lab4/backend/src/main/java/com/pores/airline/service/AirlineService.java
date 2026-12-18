package com.pores.airline.service;

import com.pores.airline.dao.AirlineDao;
import com.pores.airline.domain.Airline;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AirlineService {

    private final AirlineDao airlineDao;

    public AirlineService(AirlineDao airlineDao) {
        this.airlineDao = airlineDao;
    }

    public List<Airline> findAll() {
        return airlineDao.findAll();
    }

    public Airline findById(Long id) {
        return airlineDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airline not found: id=" + id));
    }

    public long count() {
        return airlineDao.count();
    }

    @Transactional
    public Airline create(Airline airline) {
        airline.setIataCode(airline.getIataCode().trim().toUpperCase());
        airline.setHubAirport(airline.getHubAirport().trim().toUpperCase());
        return airlineDao.create(airline);
    }

    @Transactional
    public Airline update(Long id, Airline airline) {
        findById(id);
        airline.setId(id);
        airline.setIataCode(airline.getIataCode().trim().toUpperCase());
        airline.setHubAirport(airline.getHubAirport().trim().toUpperCase());
        airlineDao.update(airline);
        return findById(id);
    }

    @Transactional
    public void delete(Long id) {
        findById(id);
        airlineDao.deleteById(id);
    }
}
