package org.delcom.u11s25008springbootcampuscomplaint.usecase;

import org.delcom.u11s25008springbootcampuscomplaint.domain.PasswordHasher;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AccessDeniedException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.EntityNotFoundException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IUserRepository;

import java.util.Comparator;
import java.util.List;

public class UserUseCase {

    private final IUserRepository users;
    private final PasswordHasher hasher;

    public UserUseCase(IUserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public List<User> listUsers(User actor) throws AccessDeniedException {
        if (actor == null || !actor.isAdmin()) {
            throw new AccessDeniedException("Hanya admin yang boleh melihat daftar pengguna");
        }
        return users.findAll().stream().sorted(Comparator.comparingInt(User::getId)).toList();
    }

    public User get(int id) throws EntityNotFoundException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna", id));
    }

    /** newPassword boleh kosong (artinya tidak diganti). */
    public User updateProfile(int userId, String name, String newPassword) throws DomainException {
        User user = get(userId);
        user.rename(name);
        if (newPassword != null && !newPassword.isEmpty()) {
            if (newPassword.length() < AuthUseCase.MIN_PASSWORD) {
                throw new ValidationException("Password minimal " + AuthUseCase.MIN_PASSWORD + " karakter");
            }
            user.changePasswordHash(hasher.hash(newPassword));
        }
        return users.save(user);
    }

    public User updatePhoto(int userId, String photoPath) throws EntityNotFoundException {
        User user = get(userId);
        user.changePhoto(photoPath);
        return users.save(user);
    }
}
