package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Reply;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IReplyRepository;

import java.util.List;

public class InMemoryReplyRepository extends InMemoryRepository<Reply> implements IReplyRepository {

    @Override
    protected int idOf(Reply e) {
        return e.id();
    }

    @Override
    protected Reply withId(Reply e, int id) {
        return e.withId(id);
    }

    @Override
    public List<Reply> findByComplaintId(int complaintId) {
        return findAll().stream().filter(r -> r.complaintId() == complaintId).toList();
    }

    @Override
    public void deleteByComplaintId(int complaintId) {
        findByComplaintId(complaintId).forEach(r -> deleteById(r.id()));
    }
}
