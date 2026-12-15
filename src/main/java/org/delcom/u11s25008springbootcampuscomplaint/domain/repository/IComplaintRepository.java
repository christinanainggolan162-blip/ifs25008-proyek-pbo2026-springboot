package org.delcom.u11s25008springbootcampuscomplaint.domain.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;

import java.util.List;

public interface IComplaintRepository extends IRepository<Complaint, Integer> {
    List<Complaint> findByUserId(int userId);
}
