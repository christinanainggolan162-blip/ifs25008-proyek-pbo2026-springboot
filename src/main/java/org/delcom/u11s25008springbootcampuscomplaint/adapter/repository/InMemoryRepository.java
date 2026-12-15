package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Implementasi generik penyimpanan di memori (untuk unit test). */
public abstract class InMemoryRepository<T> implements IRepository<T, Integer> {

    private final Map<Integer, T> store = new LinkedHashMap<>();
    private int sequence = 0;

    protected abstract int idOf(T entity);

    protected abstract T withId(T entity, int id);

    @Override
    public T save(T entity) {
        int id = idOf(entity);
        T toStore = entity;
        if (id == 0) {
            id = ++sequence;
            toStore = withId(entity, id);
        }
        store.put(id, toStore);
        return toStore;
    }

    @Override
    public Optional<T> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void deleteById(Integer id) {
        store.remove(id);
    }
}
