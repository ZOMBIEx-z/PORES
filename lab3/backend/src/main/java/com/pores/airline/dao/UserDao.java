package com.pores.airline.dao;

import com.pores.airline.domain.UserAccount;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<UserAccount> rowMapper = (rs, rowNum) -> {
        long userId = rs.getLong("id");
        Timestamp createdTs = rs.getTimestamp("created_at");
        return new UserAccount(
                userId,
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("full_name"),
                rs.getString("password_hash"),
                rs.getBoolean("enabled"),
                createdTs != null ? createdTs.toLocalDateTime() : null,
                findRolesByUserId(userId)
        );
    };

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<UserAccount> findAll() {
        return jdbcTemplate.query(
                "SELECT id, username, email, full_name, password_hash, enabled, created_at FROM users ORDER BY id",
                rowMapper
        );
    }

    public Optional<UserAccount> findById(Long id) {
        List<UserAccount> rows = jdbcTemplate.query(
                "SELECT id, username, email, full_name, password_hash, enabled, created_at FROM users WHERE id = ?",
                rowMapper,
                id
        );
        return rows.stream().findFirst();
    }

    public Optional<UserAccount> findByUsername(String username) {
        List<UserAccount> rows = jdbcTemplate.query(
                "SELECT id, username, email, full_name, password_hash, enabled, created_at FROM users WHERE LOWER(username) = LOWER(?)",
                rowMapper,
                username
        );
        return rows.stream().findFirst();
    }

    public Optional<UserAccount> findByUsernameOrEmail(String login) {
        List<UserAccount> rows = jdbcTemplate.query(
                """
                SELECT id, username, email, full_name, password_hash, enabled, created_at
                FROM users
                WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?)
                """,
                rowMapper,
                login,
                login
        );
        return rows.stream().findFirst();
    }

    public boolean existsByUsername(String username) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(?)",
                Integer.class,
                username
        );
        return count != null && count > 0;
    }

    public boolean existsByEmail(String email) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(?)",
                Integer.class,
                email
        );
        return count != null && count > 0;
    }

    public List<String> findRolesByUserId(Long userId) {
        return jdbcTemplate.queryForList(
                """
                SELECT r.name
                FROM roles r
                JOIN user_roles ur ON ur.role_id = r.id
                WHERE ur.user_id = ?
                ORDER BY r.name
                """,
                String.class,
                userId
        );
    }

    public UserAccount createWithRoles(
            String username,
            String email,
            String fullName,
            String passwordHash,
            List<String> roleNames
    ) {
        String sql = """
                INSERT INTO users (username, email, full_name, password_hash, enabled)
                VALUES (?, ?, ?, ?, TRUE)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, fullName);
            ps.setString(4, passwordHash);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Failed to obtain generated id for user");
        }
        long userId = key.longValue();

        for (String roleName : roleNames) {
            Long roleId = jdbcTemplate.queryForObject(
                    "SELECT id FROM roles WHERE name = ?",
                    Long.class,
                    roleName
            );
            if (roleId == null) {
                throw new IllegalStateException("Role not found: " + roleName);
            }
            jdbcTemplate.update(
                    "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)",
                    userId,
                    roleId
            );
        }

        return findById(userId).orElseThrow();
    }
}
