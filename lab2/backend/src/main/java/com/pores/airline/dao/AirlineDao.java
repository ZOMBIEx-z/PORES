package com.pores.airline.dao;

import com.pores.airline.domain.Airline;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class AirlineDao {

    private static final RowMapper<Airline> ROW_MAPPER = (rs, rowNum) -> new Airline(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("iata_code"),
            rs.getString("country"),
            rs.getInt("founded_year"),
            rs.getString("hub_airport")
    );

    private final JdbcTemplate jdbcTemplate;

    public AirlineDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Airline> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, iata_code, country, founded_year, hub_airport FROM airlines ORDER BY id",
                ROW_MAPPER
        );
    }

    public Optional<Airline> findById(Long id) {
        List<Airline> rows = jdbcTemplate.query(
                "SELECT id, name, iata_code, country, founded_year, hub_airport FROM airlines WHERE id = ?",
                ROW_MAPPER,
                id
        );
        return rows.stream().findFirst();
    }

    public boolean existsById(Long id) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM airlines WHERE id = ?",
                Integer.class,
                id
        );
        return count != null && count > 0;
    }

    public long count() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM airlines", Long.class);
        return total != null ? total : 0L;
    }

    public Airline create(Airline airline) {
        String sql = "INSERT INTO airlines (name, iata_code, country, founded_year, hub_airport) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, airline.getName());
            ps.setString(2, airline.getIataCode());
            ps.setString(3, airline.getCountry());
            ps.setInt(4, airline.getFoundedYear());
            ps.setString(5, airline.getHubAirport());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key != null) {
            airline.setId(key.longValue());
        }
        return airline;
    }

    public int update(Airline airline) {
        return jdbcTemplate.update(
                "UPDATE airlines SET name = ?, iata_code = ?, country = ?, founded_year = ?, hub_airport = ? WHERE id = ?",
                airline.getName(),
                airline.getIataCode(),
                airline.getCountry(),
                airline.getFoundedYear(),
                airline.getHubAirport(),
                airline.getId()
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM airlines WHERE id = ?", id);
    }
}
