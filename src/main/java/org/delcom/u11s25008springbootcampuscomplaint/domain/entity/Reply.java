package org.delcom.u11s25008springbootcampuscomplaint.domain.entity;

import java.time.LocalDateTime;

/** Balasan admin terhadap sebuah pengaduan. */
public record Reply(int id, int complaintId, int adminId, String message, LocalDateTime createdAt) {

    public Reply withId(int newId) {
        return new Reply(newId, complaintId, adminId, message, createdAt);
    }
}
