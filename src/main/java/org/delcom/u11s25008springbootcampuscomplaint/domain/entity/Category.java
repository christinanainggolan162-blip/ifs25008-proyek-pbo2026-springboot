package org.delcom.u11s25008springbootcampuscomplaint.domain.entity;

public enum Category {
    LISTRIK("Listrik"),
    AIR("Air"),
    AC("AC"),
    JARINGAN("Jaringan / Wi-Fi"),
    KEBERSIHAN("Kebersihan"),
    FURNITUR("Furnitur"),
    LAINNYA("Lainnya");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
