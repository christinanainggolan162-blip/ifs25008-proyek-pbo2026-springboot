package org.delcom.u11s25008springbootcampuscomplaint.domain.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Reply;

import java.util.List;

public interface IReplyRepository extends IRepository<Reply, Integer> {
    List<Reply> findByComplaintId(int complaintId);

    void deleteByComplaintId(int complaintId);
}
