package org.delcom.u11s25008springbootcampuscomplaint.adapter.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BCryptPasswordHasherTest {

    @Test
    void hashBerSaltDanBisaDiverifikasi() throws Exception {
        BCryptPasswordHasher h = new BCryptPasswordHasher(4);
        String a = h.hash("rahasia123");
        String b = h.hash("rahasia123");
        assertTrue(a.startsWith("$2"));
        assertEquals(60, a.length());
        assertNotEquals(a, b);
        assertTrue(h.matches("rahasia123", a));
        assertFalse(h.matches("salah", a));
        assertFalse(h.matches("rahasia123", "bukan-bcrypt"));
    }

    @Test
    void konstruktorBawaan() throws Exception {
        BCryptPasswordHasher h = new BCryptPasswordHasher();
        assertTrue(h.matches("x", h.hash("x")));
    }
}
