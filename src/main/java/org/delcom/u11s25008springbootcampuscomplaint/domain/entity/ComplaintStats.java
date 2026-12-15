package org.delcom.u11s25008springbootcampuscomplaint.domain.entity;

import java.util.Map;

/** Ringkasan statistik pengaduan (kartu ringkasan dan dashboard admin). */
public record ComplaintStats(int total,
                             Map<ComplaintStatus, Long> byStatus,
                             Map<Category, Long> byCategory,
                             Map<String, Long> byBuilding,
                             long urgentOpen) {

    /** Pengaduan yang masih diproses (Ditinjau + Diproses). */
    public long inProgress() {
        return byStatus.get(ComplaintStatus.DITINJAU) + byStatus.get(ComplaintStatus.DIPROSES);
    }
}
