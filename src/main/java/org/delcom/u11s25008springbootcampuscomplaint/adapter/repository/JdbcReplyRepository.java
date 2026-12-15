package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Reply;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IReplyRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class JdbcReplyRepository implements IReplyRepository {

    private static final RowMapper<Reply> MAPPER = (rs, i) -> new Reply(
            rs.getInt("id"), rs.getInt("complaint_id"), rs.getInt("admin_id"),
            rs.getString("message"), rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbc;

    public JdbcReplyRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Reply save(Reply r) {
        int id = JdbcSupport.insert(jdbc,
                "INSERT INTO replies (complaint_id, admin_id, message, created_at) VALUES (?,?,?,?)",
                r.complaintId(), r.adminId(), r.message(), JdbcSupport.ts(r.createdAt()));
        return r.withId(id);
    }

    @Override
    public Optional<Reply> findById(Integer id) {
        return jdbc.query("SELECT * FROM replies WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Reply> findAll() {
        return jdbc.query("SELECT * FROM replies ORDER BY id", MAPPER);
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM replies WHERE id=?", id);
    }

    @Override
    public List<Reply> findByComplaintId(int complaintId) {
        return jdbc.query("SELECT * FROM replies WHERE complaint_id=? ORDER BY id", MAPPER, complaintId);
    }

    @Override
    public void deleteByComplaintId(int complaintId) {
        jdbc.update("DELETE FROM replies WHERE complaint_id=?", complaintId);
    }
}
