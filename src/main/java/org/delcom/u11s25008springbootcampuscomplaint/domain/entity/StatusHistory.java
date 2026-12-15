package org.delcom.u11s25008springbootcampuscomplaint.domain.entity;

import java.time.LocalDateTime;

/** Jejak perubahan status. fromStatus null berarti pengaduan baru dibuat. */
public record StatusHistory(int id, int complaintId, ComplaintStatus fromStatus,
                            ComplaintStatus toStatus, LocalDateTime changedAt) {

    public StatusHistory withId(int newId) {
        return new StatusHistory(newId, complaintId, fromStatus, toStatus, changedAt);
    }
}
