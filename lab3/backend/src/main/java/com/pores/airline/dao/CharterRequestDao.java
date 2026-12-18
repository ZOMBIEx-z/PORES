package com.pores.airline.dao;

import com.pores.airline.domain.AircraftType;
import com.pores.airline.domain.CharterRequest;
import com.pores.airline.domain.CharterStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class CharterRequestDao {

    private static final String BASE_SELECT = """
            SELECT cr.id,
                   cr.user_id,
                   u.username,
                   u.full_name AS user_full_name,
                   cr.aircraft_id,
                   a.registration_number,
                   m.model_name,
                   al.name AS airline_name,
                   m.aircraft_type,
                   cr.departure_date,
                   cr.passenger_count,
                   cr.cargo_tons,
                   cr.route_from,
                   cr.route_to,
                   cr.notes,
                   cr.status,
                   cr.created_at
            FROM charter_requests cr
            JOIN users u ON u.id = cr.user_id
            JOIN aircrafts a ON a.id = cr.aircraft_id
            JOIN aircraft_models m ON m.id = a.model_id
            JOIN airlines al ON al.id = a.airline_id
            """;

    private static final RowMapper<CharterRequest> ROW_MAPPER = (rs, rowNum) -> {
        CharterRequest req = new CharterRequest();
        req.setId(rs.getLong("id"));
        req.setUserId(rs.getLong("user_id"));
        req.setUsername(rs.getString("username"));
        req.setUserFullName(rs.getString("user_full_name"));
        req.setAircraftId(rs.getLong("aircraft_id"));
        req.setRegistrationNumber(rs.getString("registration_number"));
        req.setModelName(rs.getString("model_name"));
        req.setAirlineName(rs.getString("airline_name"));
        req.setAircraftType(AircraftType.valueOf(rs.getString("aircraft_type")));
        req.setDepartureDate(rs.getDate("departure_date").toLocalDate());
        req.setPassengerCount(rs.getInt("passenger_count"));
        req.setCargoTons(rs.getDouble("cargo_tons"));
        req.setRouteFrom(rs.getString("route_from"));
        req.setRouteTo(rs.getString("route_to"));
        req.setNotes(rs.getString("notes"));
        req.setStatus(CharterStatus.valueOf(rs.getString("status")));
        Timestamp createdTs = rs.getTimestamp("created_at");
        req.setCreatedAt(createdTs != null ? createdTs.toLocalDateTime() : null);
        return req;
    };

    private final JdbcTemplate jdbcTemplate;

    public CharterRequestDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CharterRequest> findAll() {
        return jdbcTemplate.query(BASE_SELECT + " ORDER BY cr.created_at DESC, cr.id DESC", ROW_MAPPER);
    }

    public List<CharterRequest> findByUserId(Long userId) {
        return jdbcTemplate.query(
                BASE_SELECT + " WHERE cr.user_id = ? ORDER BY cr.created_at DESC, cr.id DESC",
                ROW_MAPPER,
                userId
        );
    }

    public Optional<CharterRequest> findById(Long id) {
        List<CharterRequest> rows = jdbcTemplate.query(
                BASE_SELECT + " WHERE cr.id = ?",
                ROW_MAPPER,
                id
        );
        return rows.stream().findFirst();
    }

    public long count() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM charter_requests", Long.class);
        return total != null ? total : 0L;
    }

    public CharterRequest create(
            Long userId,
            Long aircraftId,
            LocalDate departureDate,
            int passengerCount,
            double cargoTons,
            String routeFrom,
            String routeTo,
            String notes,
            CharterStatus status
    ) {
        String sql = """
                INSERT INTO charter_requests (
                    user_id, aircraft_id, departure_date, passenger_count,
                    cargo_tons, route_from, route_to, notes, status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, userId);
            ps.setLong(2, aircraftId);
            ps.setDate(3, Date.valueOf(departureDate));
            ps.setInt(4, passengerCount);
            ps.setDouble(5, cargoTons);
            ps.setString(6, routeFrom);
            ps.setString(7, routeTo);
            ps.setString(8, notes);
            ps.setString(9, status.name());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Failed to obtain generated id for charter request");
        }
        return findById(key.longValue()).orElseThrow();
    }

    public int updateStatus(Long id, CharterStatus status) {
        return jdbcTemplate.update(
                "UPDATE charter_requests SET status = ? WHERE id = ?",
                status.name(),
                id
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM charter_requests WHERE id = ?", id);
    }
}
