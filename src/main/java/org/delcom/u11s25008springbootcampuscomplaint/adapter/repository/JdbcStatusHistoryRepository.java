package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStatus;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.StatusHistory;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IStatusHistoryRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class JdbcStatusHistoryRepository implements IStatusHistoryRepository {

    private static final RowMapper<StatusHistory> MAPPER = (rs, i) -> {
        String from = rs.getString("from_status");
        return new StatusHistory(rs.getInt("id"), rs.getInt("complaint_id"),
                from == null ? null : ComplaintStatus.valueOf(from),
                ComplaintStatus.valueOf(rs.getString("to_status")),
                rs.getTimestamp("changed_at").toLocalDateTime());
    };

    private final JdbcTemplate jdbc;

    public JdbcStatusHistoryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public StatusHistory save(StatusHistory h) {
        int id = JdbcSupport.insert(jdbc,
                "INSERT INTO status_history (complaint_id, from_status, to_status, changed_at) VALUES (?,?,?,?)",
                h.complaintId(), h.fromStatus() == null ? null : h.fromStatus().name(),
                h.toStatus().name(), JdbcSupport.ts(h.changedAt()));
        return h.withId(id);
    }

    @Override
    public Optional<StatusHistory> findById(Integer id) {
        return jdbc.query("SELECT * FROM status_history WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<StatusHistory> findAll() {
        return jdbc.query("SELECT * FROM status_history ORDER BY id", MAPPER);
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM status_history WHERE id=?", id);
    }

    @Override
    public List<StatusHistory> findByComplaintId(int complaintId) {
        return jdbc.query("SELECT * FROM status_history WHERE complaint_id=? ORDER BY id", MAPPER, complaintId);
    }

    @Override
    public void deleteByComplaintId(int complaintId) {
        jdbc.update("DELETE FROM status_history WHERE complaint_id=?", complaintId);
    }
}
