package org.delcom.u11s25008springbootcampuscomplaint.domain.entity;

import java.util.Comparator;

/** Pilihan pengurutan pengaduan; tiap opsi membawa Comparator. */
public enum SortOption {
    NEWEST("Terbaru", Comparator.comparing(Complaint::getCreatedAt).reversed()),
    OLDEST("Terlama", Comparator.comparing(Complaint::getCreatedAt)),
    URGENCY_HIGH("Urgensi tertinggi",
            Comparator.<Complaint>comparingInt(c -> c.getUrgency().getWeight()).reversed()
                    .thenComparing(Comparator.comparing(Complaint::getCreatedAt).reversed())),
    STATUS("Status",
            Comparator.<Complaint>comparingInt(c -> c.getStatus().ordinal())
                    .thenComparing(Comparator.comparing(Complaint::getCreatedAt).reversed()));

    private final String label;
    private final Comparator<Complaint> comparator;

    SortOption(String label, Comparator<Complaint> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String getLabel() {
        return label;
    }

    public Comparator<Complaint> getComparator() {
        return comparator;
    }
}
