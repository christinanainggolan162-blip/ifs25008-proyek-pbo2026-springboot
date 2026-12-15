package org.delcom.u11s25008springbootcampuscomplaint.domain.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.StatusHistory;

import java.util.List;

public interface IStatusHistoryRepository extends IRepository<StatusHistory, Integer> {
    List<StatusHistory> findByComplaintId(int complaintId);

    void deleteByComplaintId(int complaintId);
}
