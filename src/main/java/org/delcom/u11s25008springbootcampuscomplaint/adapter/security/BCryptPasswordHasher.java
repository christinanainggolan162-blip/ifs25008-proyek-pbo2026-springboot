package org.delcom.u11s25008springbootcampuscomplaint.adapter.security;

import org.delcom.u11s25008springbootcampuscomplaint.domain.PasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Hash password dengan BCrypt (salt acak otomatis, adaptif). Bukan SHA-256. */
public class BCryptPasswordHasher implements PasswordHasher {

    private final BCryptPasswordEncoder encoder;

    public BCryptPasswordHasher() {
        this(10);
    }

    /** strength 4..31; nilai kecil hanya untuk test agar cepat. */
    public BCryptPasswordHasher(int strength) {
        this.encoder = new BCryptPasswordEncoder(strength);
    }

    @Override
    public String hash(String raw) {
        return encoder.encode(raw);
    }

    @Override
    public boolean matches(String raw, String hash) {
        return encoder.matches(raw, hash);
    }
}
