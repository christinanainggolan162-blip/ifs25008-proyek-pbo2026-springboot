package org.delcom.u11s25008springbootcampuscomplaint.domain.exception;

/** Exception dasar (checked) untuk seluruh kesalahan domain. */
public class DomainException extends Exception {
    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
