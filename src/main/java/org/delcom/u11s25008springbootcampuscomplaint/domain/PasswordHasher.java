package org.delcom.u11s25008springbootcampuscomplaint.domain;

/**
 * Port hashing password. Implementasi (BCrypt, salted) ada di adapter/security,
 * sehingga domain tetap bebas dari Spring.
 */
public interface PasswordHasher {

    String hash(String raw);

    boolean matches(String raw, String hash);
}
