package com.pores.airline.dao;

import com.pores.airline.domain.Manufacturer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class ManufacturerDao {

    private static final RowMapper<Manufacturer> ROW_MAPPER = (rs, rowNum) -> new Manufacturer(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("country"),
            rs.getInt("founded_year")
    );

    private final JdbcTemplate jdbcTemplate;

    public ManufacturerDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Manufacturer> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, country, founded_year FROM manufacturers ORDER BY id",
                ROW_MAPPER
        );
    }

    public Optional<Manufacturer> findById(Long id) {
        List<Manufacturer> rows = jdbcTemplate.query(
                "SELECT id, name, country, founded_year FROM manufacturers WHERE id = ?",
                ROW_MAPPER,
                id
        );
        return rows.stream().findFirst();
    }

    public boolean existsById(Long id) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM manufacturers WHERE id = ?",
                Integer.class,
                id
        );
        return count != null && count > 0;
    }

    public long count() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM manufacturers", Long.class);
        return total != null ? total : 0L;
    }

    public Manufacturer create(Manufacturer manufacturer) {
        String sql = "INSERT INTO manufacturers (name, country, founded_year) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, manufacturer.getName());
            ps.setString(2, manufacturer.getCountry());
            ps.setInt(3, manufacturer.getFoundedYear());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key != null) {
            manufacturer.setId(key.longValue());
        }
        return manufacturer;
    }

    public int update(Manufacturer manufacturer) {
        return jdbcTemplate.update(
                "UPDATE manufacturers SET name = ?, country = ?, founded_year = ? WHERE id = ?",
                manufacturer.getName(),
                manufacturer.getCountry(),
                manufacturer.getFoundedYear(),
                manufacturer.getId()
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM manufacturers WHERE id = ?", id);
    }
}
