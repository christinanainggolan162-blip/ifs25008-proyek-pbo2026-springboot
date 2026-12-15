package org.delcom.u11s25008springbootcampuscomplaint.domain.exception;

/** Layanan AI gagal (timeout, error jaringan, respons tidak valid). */
public class AiException extends DomainException {
    public AiException(String message) {
        super(message);
    }

    public AiException(String message, Throwable cause) {
        super(message, cause);
    }
}
