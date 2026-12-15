package org.delcom.u11s25008springbootcampuscomplaint.domain.entity;

public enum Urgency {
    RENDAH("Rendah", 1),
    SEDANG("Sedang", 2),
    TINGGI("Tinggi", 3);

    private final String label;
    private final int weight;

    Urgency(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public int getWeight() {
        return weight;
    }
}
