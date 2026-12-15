package org.delcom.u11s25008springbootcampuscomplaint.domain.exception;

/** Entitas dengan ID tertentu tidak ditemukan. */
public class EntityNotFoundException extends DomainException {
    public EntityNotFoundException(String entity, int id) {
        super(entity + " dengan ID " + id + " tidak ditemukan");
    }
}
