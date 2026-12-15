package org.delcom.u11s25008springbootcampuscomplaint.domain.exception;

/** Pengguna tidak berhak melakukan aksi tersebut. */
public class AccessDeniedException extends DomainException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
