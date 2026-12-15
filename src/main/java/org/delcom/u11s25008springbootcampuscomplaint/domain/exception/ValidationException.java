package org.delcom.u11s25008springbootcampuscomplaint.domain.exception;

/** Validasi input atau aturan bisnis gagal. */
public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(message);
    }
}
