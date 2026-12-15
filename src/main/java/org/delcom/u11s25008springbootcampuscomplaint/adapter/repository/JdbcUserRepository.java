package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Role;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IUserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class JdbcUserRepository implements IUserRepository {

    private static final RowMapper<User> MAPPER = (rs, i) -> new User(
            rs.getInt("id"), rs.getString("username"), rs.getString("full_name"),
            rs.getString("password_hash"), Role.valueOf(rs.getString("role")), rs.getString("photo_path"));

    private final JdbcTemplate jdbc;

    public JdbcUserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public User save(User u) {
        if (u.getId() == 0) {
            int id = JdbcSupport.insert(jdbc,
                    "INSERT INTO users (username, full_name, password_hash, role, photo_path) VALUES (?,?,?,?,?)",
                    u.getUsername(), u.getName(), u.getPasswordHash(), u.getRole().name(), u.getPhotoPath());
            return u.withId(id);
        }
        jdbc.update("UPDATE users SET full_name=?, password_hash=?, photo_path=? WHERE id=?",
                u.getName(), u.getPasswordHash(), u.getPhotoPath(), u.getId());
        return u;
    }

    @Override
    public Optional<User> findById(Integer id) {
        return jdbc.query("SELECT * FROM users WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        return jdbc.query("SELECT * FROM users ORDER BY id", MAPPER);
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM users WHERE id=?", id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jdbc.query("SELECT * FROM users WHERE LOWER(username)=LOWER(?)", MAPPER, username)
                .stream().findFirst();
    }
}
