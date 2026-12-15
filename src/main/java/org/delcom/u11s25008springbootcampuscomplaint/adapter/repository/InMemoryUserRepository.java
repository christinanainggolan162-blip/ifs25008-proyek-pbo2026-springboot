package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IUserRepository;

import java.util.Optional;

public class InMemoryUserRepository extends InMemoryRepository<User> implements IUserRepository {

    @Override
    protected int idOf(User e) {
        return e.getId();
    }

    @Override
    protected User withId(User e, int id) {
        return e.withId(id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findAll().stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst();
    }
}
