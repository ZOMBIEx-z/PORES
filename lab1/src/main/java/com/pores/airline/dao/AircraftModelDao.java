package com.pores.airline.dao;

import com.pores.airline.domain.AircraftModel;
import com.pores.airline.domain.AircraftType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class AircraftModelDao {

    private static final String BASE_SELECT = """
            SELECT m.id,
                   m.manufacturer_id,
                   mf.name AS manufacturer_name,
                   m.model_name,
                   m.aircraft_type,
                   m.passenger_capacity,
                   m.cargo_capacity_tons,
                   m.flight_range_km,
                   m.fuel_consumption_lph,
                   m.cruise_speed_kmh
            FROM aircraft_models m
            JOIN manufacturers mf ON mf.id = m.manufacturer_id
            """;

    private static final RowMapper<AircraftModel> ROW_MAPPER = (rs, rowNum) -> new AircraftModel(
            rs.getLong("id"),
            rs.getLong("manufacturer_id"),
            rs.getString("manufacturer_name"),
            rs.getString("model_name"),
            AircraftType.valueOf(rs.getString("aircraft_type")),
            rs.getInt("passenger_capacity"),
            rs.getDouble("cargo_capacity_tons"),
            rs.getInt("flight_range_km"),
            rs.getDouble("fuel_consumption_lph"),
            rs.getInt("cruise_speed_kmh")
    );

    private final JdbcTemplate jdbcTemplate;

    public AircraftModelDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<AircraftModel> findAll() {
        return jdbcTemplate.query(BASE_SELECT + " ORDER BY m.id", ROW_MAPPER);
    }

    public Optional<AircraftModel> findById(Long id) {
        List<AircraftModel> rows = jdbcTemplate.query(BASE_SELECT + " WHERE m.id = ?", ROW_MAPPER, id);
        return rows.stream().findFirst();
    }

    public boolean existsById(Long id) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM aircraft_models WHERE id = ?",
                Integer.class,
                id
        );
        return count != null && count > 0;
    }

    public long count() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM aircraft_models", Long.class);
        return total != null ? total : 0L;
    }

    public AircraftModel create(AircraftModel model) {
        String sql = """
                INSERT INTO aircraft_models (
                    manufacturer_id, model_name, aircraft_type, passenger_capacity,
                    cargo_capacity_tons, flight_range_km, fuel_consumption_lph, cruise_speed_kmh
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, model.getManufacturerId());
            ps.setString(2, model.getModelName());
            ps.setString(3, model.getAircraftType().name());
            ps.setInt(4, model.getPassengerCapacity());
            ps.setDouble(5, model.getCargoCapacityTons());
            ps.setInt(6, model.getFlightRangeKm());
            ps.setDouble(7, model.getFuelConsumptionLph());
            ps.setInt(8, model.getCruiseSpeedKmh());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key != null) {
            return findById(key.longValue()).orElse(model);
        }
        return model;
    }

    public int update(AircraftModel model) {
        return jdbcTemplate.update(
                """
                UPDATE aircraft_models
                SET manufacturer_id = ?,
                    model_name = ?,
                    aircraft_type = ?,
                    passenger_capacity = ?,
                    cargo_capacity_tons = ?,
                    flight_range_km = ?,
                    fuel_consumption_lph = ?,
                    cruise_speed_kmh = ?
                WHERE id = ?
                """,
                model.getManufacturerId(),
                model.getModelName(),
                model.getAircraftType().name(),
                model.getPassengerCapacity(),
                model.getCargoCapacityTons(),
                model.getFlightRangeKm(),
                model.getFuelConsumptionLph(),
                model.getCruiseSpeedKmh(),
                model.getId()
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM aircraft_models WHERE id = ?", id);
    }
}
