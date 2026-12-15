package org.delcom.u11s25008springbootcampuscomplaint.domain.repository;

import java.util.List;
import java.util.Optional;

/** Port penyimpanan generik. save() = insert (id 0) atau update. */
public interface IRepository<T, ID> {
    T save(T entity);

    Optional<T> findById(ID id);

    /** Mengembalikan salinan list (defensive copy). */
    List<T> findAll();

    void deleteById(ID id);
}
