package org.delcom.u11s25008springbootcampuscomplaint.domain;

/** Helper teks murni (tanpa dependency framework). */
public final class Texts {

    private Texts() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
