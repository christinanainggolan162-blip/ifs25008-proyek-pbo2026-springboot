package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IComplaintRepository;

import java.util.List;

public class InMemoryComplaintRepository extends InMemoryRepository<Complaint> implements IComplaintRepository {

    @Override
    protected int idOf(Complaint e) {
        return e.getId();
    }

    @Override
    protected Complaint withId(Complaint e, int id) {
        return e.withId(id);
    }

    @Override
    public List<Complaint> findByUserId(int userId) {
        return findAll().stream().filter(c -> c.isOwnedBy(userId)).toList();
    }
}
