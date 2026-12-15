package org.delcom.u11s25008springbootcampuscomplaint.domain.entity;

import java.util.EnumSet;
import java.util.Set;

/**
 * Status pengaduan beserta aturan transisinya.
 * BARU -> DITINJAU -> DIPROSES -> SELESAI, dan DITOLAK dari BARU/DITINJAU.
 */
public enum ComplaintStatus {
    BARU("Baru"),
    DITINJAU("Ditinjau"),
    DIPROSES("Diproses"),
    SELESAI("Selesai"),
    DITOLAK("Ditolak");

    private final String label;

    ComplaintStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public Set<ComplaintStatus> allowedNext() {
        return switch (this) {
            case BARU -> EnumSet.of(DITINJAU, DITOLAK);
            case DITINJAU -> EnumSet.of(DIPROSES, DITOLAK);
            case DIPROSES -> EnumSet.of(SELESAI);
            default -> EnumSet.noneOf(ComplaintStatus.class);
        };
    }

    public boolean canTransitionTo(ComplaintStatus next) {
        return allowedNext().contains(next);
    }

    public boolean isFinal() {
        return allowedNext().isEmpty();
    }
}
