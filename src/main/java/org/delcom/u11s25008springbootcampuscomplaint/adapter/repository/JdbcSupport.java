package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

/** Helper kecil untuk INSERT yang mengembalikan ID hasil generate (PostgreSQL dan H2). */
final class JdbcSupport {

    private JdbcSupport() {
    }

    static int insert(JdbcTemplate jdbc, String sql, Object... args) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            return ps;
        }, keys);
        Map<String, Object> map = Objects.requireNonNull(keys.getKeys(), "ID hasil generate tidak ditemukan");
        Object id = map.entrySet().stream()
                .filter(e -> e.getKey().equalsIgnoreCase("id"))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElseThrow();
        return ((Number) id).intValue();
    }

    static Timestamp ts(LocalDateTime t) {
        return Timestamp.valueOf(t);
    }
}
