package com.pores.airline.dao;

import com.pores.airline.domain.Aircraft;
import com.pores.airline.domain.AircraftStatus;
import com.pores.airline.domain.AircraftType;
import com.pores.airline.domain.CargoAircraft;
import com.pores.airline.domain.PassengerAircraft;
import com.pores.airline.domain.RegionalAircraft;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

@Repository
public class AircraftDao {

    private static final String BASE_SELECT = """
            SELECT a.id,
                   a.airline_id,
                   al.name AS airline_name,
                   a.model_id,
                   m.model_name,
                   mf.name AS manufacturer_name,
                   m.aircraft_type,
                   a.registration_number,
                   a.manufacture_year,
                   a.status,
                   a.flight_hours,
                   m.passenger_capacity,
                   m.cargo_capacity_tons,
                   m.flight_range_km,
                   m.fuel_consumption_lph,
                   m.cruise_speed_kmh,
                   a.business_seats,
                   a.max_pallet_count,
                   a.short_runway_capable
            FROM aircrafts a
            JOIN airlines al ON al.id = a.airline_id
            JOIN aircraft_models m ON m.id = a.model_id
            JOIN manufacturers mf ON mf.id = m.manufacturer_id
            """;

    private static final RowMapper<Aircraft> ROW_MAPPER = (rs, rowNum) -> {
        AircraftType type = AircraftType.valueOf(rs.getString("aircraft_type"));
        Aircraft aircraft;
        switch (type) {
            case PASSENGER -> {
                PassengerAircraft passenger = new PassengerAircraft();
                passenger.setBusinessSeats((Integer) rs.getObject("business_seats"));
                aircraft = passenger;
            }
            case CARGO -> {
                CargoAircraft cargo = new CargoAircraft();
                cargo.setMaxPalletCount((Integer) rs.getObject("max_pallet_count"));
                aircraft = cargo;
            }
            case REGIONAL -> {
                RegionalAircraft regional = new RegionalAircraft();
                regional.setShortRunwayCapable((Boolean) rs.getObject("short_runway_capable"));
                aircraft = regional;
            }
            default -> throw new IllegalStateException("Unsupported aircraft type: " + type);
        }

        aircraft.setId(rs.getLong("id"));
        aircraft.setAirlineId(rs.getLong("airline_id"));
        aircraft.setAirlineName(rs.getString("airline_name"));
        aircraft.setModelId(rs.getLong("model_id"));
        aircraft.setModelName(rs.getString("model_name"));
        aircraft.setManufacturerName(rs.getString("manufacturer_name"));
        aircraft.setRegistrationNumber(rs.getString("registration_number"));
        aircraft.setManufactureYear(rs.getInt("manufacture_year"));
        aircraft.setStatus(AircraftStatus.valueOf(rs.getString("status")));
        aircraft.setFlightHours(rs.getInt("flight_hours"));
        aircraft.setPassengerCapacity(rs.getInt("passenger_capacity"));
        aircraft.setCargoCapacityTons(rs.getDouble("cargo_capacity_tons"));
        aircraft.setFlightRangeKm(rs.getInt("flight_range_km"));
        aircraft.setFuelConsumptionLph(rs.getDouble("fuel_consumption_lph"));
        aircraft.setCruiseSpeedKmh(rs.getInt("cruise_speed_kmh"));
        return aircraft;
    };

    private final JdbcTemplate jdbcTemplate;

    public AircraftDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Aircraft> findAll() {
        return jdbcTemplate.query(BASE_SELECT + " ORDER BY a.id", ROW_MAPPER);
    }

    public Optional<Aircraft> findById(Long id) {
        List<Aircraft> rows = jdbcTemplate.query(BASE_SELECT + " WHERE a.id = ?", ROW_MAPPER, id);
        return rows.stream().findFirst();
    }

    public long count() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM aircrafts", Long.class);
        return total != null ? total : 0L;
    }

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
        String sql = """
                INSERT INTO aircrafts (
                    airline_id, model_id, registration_number, manufacture_year,
                    status, flight_hours, business_seats, max_pallet_count, short_runway_capable
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, airlineId);
            ps.setLong(2, modelId);
            ps.setString(3, registrationNumber);
            ps.setInt(4, manufactureYear);
            ps.setString(5, status.name());
            ps.setInt(6, flightHours);
            if (businessSeats != null) {
                ps.setInt(7, businessSeats);
            } else {
                ps.setNull(7, Types.INTEGER);
            }
            if (maxPalletCount != null) {
                ps.setInt(8, maxPalletCount);
            } else {
                ps.setNull(8, Types.INTEGER);
            }
            if (shortRunwayCapable != null) {
                ps.setBoolean(9, shortRunwayCapable);
            } else {
                ps.setNull(9, Types.BOOLEAN);
            }
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Failed to obtain generated id for aircraft");
        }
        return findById(key.longValue()).orElseThrow();
    }

    public int update(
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
        return jdbcTemplate.update(
                """
                UPDATE aircrafts
                SET airline_id = ?,
                    model_id = ?,
                    registration_number = ?,
                    manufacture_year = ?,
                    status = ?,
                    flight_hours = ?,
                    business_seats = ?,
                    max_pallet_count = ?,
                    short_runway_capable = ?
                WHERE id = ?
                """,
                airlineId,
                modelId,
                registrationNumber,
                manufactureYear,
                status.name(),
                flightHours,
                businessSeats,
                maxPalletCount,
                shortRunwayCapable,
                id
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM aircrafts WHERE id = ?", id);
    }

    public List<Aircraft> findByAirlineId(Long airlineId, boolean activeOnly) {
        String sql = BASE_SELECT + " WHERE a.airline_id = ?"
                + (activeOnly ? " AND a.status = 'ACTIVE'" : "")
                + " ORDER BY a.id";
        return jdbcTemplate.query(sql, ROW_MAPPER, airlineId);
    }

    public List<Aircraft> findByAirlineIdSortedByRange(Long airlineId, boolean ascending, boolean activeOnly) {
        String direction = ascending ? "ASC" : "DESC";
        String sql = BASE_SELECT + " WHERE a.airline_id = ?"
                + (activeOnly ? " AND a.status = 'ACTIVE'" : "")
                + " ORDER BY m.flight_range_km " + direction + ", a.id ASC";
        return jdbcTemplate.query(sql, ROW_MAPPER, airlineId);
    }

    public List<Aircraft> findByAirlineIdAndFuelRange(
            Long airlineId,
            double minFuel,
            double maxFuel,
            AircraftType type
    ) {
        if (type == null) {
            String sql = BASE_SELECT
                    + " WHERE a.airline_id = ? AND m.fuel_consumption_lph BETWEEN ? AND ?"
                    + " ORDER BY m.fuel_consumption_lph ASC, a.id ASC";
            return jdbcTemplate.query(sql, ROW_MAPPER, airlineId, minFuel, maxFuel);
        }
        String sql = BASE_SELECT
                + " WHERE a.airline_id = ? AND m.fuel_consumption_lph BETWEEN ? AND ? AND m.aircraft_type = ?"
                + " ORDER BY m.fuel_consumption_lph ASC, a.id ASC";
        return jdbcTemplate.query(sql, ROW_MAPPER, airlineId, minFuel, maxFuel, type.name());
    }

    public int updateStatus(Long id, AircraftStatus status) {
        return jdbcTemplate.update("UPDATE aircrafts SET status = ? WHERE id = ?", status.name(), id);
    }

    public int transferToAirline(Long id, Long targetAirlineId) {
        return jdbcTemplate.update("UPDATE aircrafts SET airline_id = ? WHERE id = ?", targetAirlineId, id);
    }
}
