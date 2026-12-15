package org.delcom.u11s25008springbootcampuscomplaint.domain.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;

import java.util.Optional;

public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}
