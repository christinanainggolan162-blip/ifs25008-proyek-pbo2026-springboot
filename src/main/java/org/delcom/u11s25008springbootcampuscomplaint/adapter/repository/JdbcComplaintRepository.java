package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStatus;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IComplaintRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class JdbcComplaintRepository implements IComplaintRepository {

    private static final RowMapper<Complaint> MAPPER = (rs, i) -> new Complaint(
            rs.getInt("id"), rs.getInt("user_id"), rs.getString("title"), rs.getString("description"),
            rs.getString("building"), rs.getString("room"),
            Category.valueOf(rs.getString("category")), Urgency.valueOf(rs.getString("urgency")),
            ComplaintStatus.valueOf(rs.getString("status")), rs.getString("photo_path"),
            rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbc;

    public JdbcComplaintRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Complaint save(Complaint c) {
        if (c.getId() == 0) {
            int id = JdbcSupport.insert(jdbc,
                    "INSERT INTO complaints (user_id, title, description, building, room, category, urgency,"
                            + " status, photo_path, created_at) VALUES (?,?,?,?,?,?,?,?,?,?)",
                    c.getUserId(), c.getTitle(), c.getDescription(), c.getBuilding(), c.getRoom(),
                    c.getCategory().name(), c.getUrgency().name(), c.getStatus().name(),
                    c.getPhotoPath(), JdbcSupport.ts(c.getCreatedAt()));
            return c.withId(id);
        }
        jdbc.update("UPDATE complaints SET title=?, description=?, building=?, room=?, category=?, urgency=?,"
                        + " status=?, photo_path=? WHERE id=?",
                c.getTitle(), c.getDescription(), c.getBuilding(), c.getRoom(), c.getCategory().name(),
                c.getUrgency().name(), c.getStatus().name(), c.getPhotoPath(), c.getId());
        return c;
    }

    @Override
    public Optional<Complaint> findById(Integer id) {
        return jdbc.query("SELECT * FROM complaints WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Complaint> findAll() {
        return jdbc.query("SELECT * FROM complaints ORDER BY id DESC", MAPPER);
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM complaints WHERE id=?", id);
    }

    @Override
    public List<Complaint> findByUserId(int userId) {
        return jdbc.query("SELECT * FROM complaints WHERE user_id=? ORDER BY id DESC", MAPPER, userId);
    }
}
