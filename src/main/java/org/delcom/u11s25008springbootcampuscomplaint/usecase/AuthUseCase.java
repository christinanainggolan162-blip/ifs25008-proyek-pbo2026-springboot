package org.delcom.u11s25008springbootcampuscomplaint.usecase;

import org.delcom.u11s25008springbootcampuscomplaint.domain.PasswordHasher;
import org.delcom.u11s25008springbootcampuscomplaint.domain.Texts;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Role;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IUserRepository;

import java.util.regex.Pattern;

/** Registrasi, login, dan seed admin. Tidak mengandung komponen UI. */
public class AuthUseCase {

    public static final int MIN_PASSWORD = 8;

    private static final Pattern USERNAME = Pattern.compile("^[a-zA-Z0-9_.]{3,30}$");

    private final IUserRepository users;
    private final PasswordHasher hasher;

    public AuthUseCase(IUserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public User register(String username, String name, String password) throws ValidationException {
        if (username == null || !USERNAME.matcher(username.trim()).matches()) {
            throw new ValidationException("Username 3-30 karakter (huruf, angka, titik, garis bawah)");
        }
        if (Texts.isBlank(name)) {
            throw new ValidationException("Nama lengkap tidak boleh kosong");
        }
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new ValidationException("Password minimal " + MIN_PASSWORD + " karakter");
        }
        String uname = username.trim();
        if (users.findByUsername(uname).isPresent()) {
            throw new ValidationException("Username sudah dipakai");
        }
        return users.save(new User(0, uname, name.trim(), hasher.hash(password), Role.USER, null));
    }

    public User login(String username, String password) throws ValidationException {
        if (Texts.isBlank(username)) {
            throw new ValidationException("Username wajib diisi");
        }
        if (Texts.isBlank(password)) {
            throw new ValidationException("Password wajib diisi");
        }
        return users.findByUsername(username.trim())
                .filter(u -> hasher.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
    }

    /**
     * Membuat akun admin bila belum ada, lalu mengembalikan akun admin tersebut.
     * Mengembalikan null bila ROOT_USERNAME / ROOT_PASSWORD kosong.
     */
    public User seedAdmin(String username, String password) {
        if (Texts.isBlank(username) || Texts.isBlank(password)) {
            return null;
        }
        return users.findByUsername(username.trim()).orElseGet(() ->
                users.save(new User(0, username.trim(), "Administrator", hasher.hash(password), Role.ADMIN, null)));
    }
}
