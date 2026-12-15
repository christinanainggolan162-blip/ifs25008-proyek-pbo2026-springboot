package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.StatusHistory;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IStatusHistoryRepository;

import java.util.List;

public class InMemoryStatusHistoryRepository extends InMemoryRepository<StatusHistory>
        implements IStatusHistoryRepository {

    @Override
    protected int idOf(StatusHistory e) {
        return e.id();
    }

    @Override
    protected StatusHistory withId(StatusHistory e, int id) {
        return e.withId(id);
    }

    @Override
    public List<StatusHistory> findByComplaintId(int complaintId) {
        return findAll().stream().filter(h -> h.complaintId() == complaintId).toList();
    }

    @Override
    public void deleteByComplaintId(int complaintId) {
        findByComplaintId(complaintId).forEach(h -> deleteById(h.id()));
    }
}
