package org.delcom.u11s25008springbootcampuscomplaint.domain.entity;

import org.delcom.u11s25008springbootcampuscomplaint.domain.Texts;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;

public class User {

    private final int id;
    private final String username;
    private String name;
    private String passwordHash;
    private final Role role;
    private String photoPath;

    public User(int id, String username, String name, String passwordHash, Role role, String photoPath) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.passwordHash = passwordHash;
        this.role = role;
        this.photoPath = photoPath;
    }

    public User withId(int newId) {
        return new User(newId, username, name, passwordHash, role, photoPath);
    }

    public void rename(String newName) throws ValidationException {
        if (Texts.isBlank(newName)) {
            throw new ValidationException("Nama tidak boleh kosong");
        }
        this.name = newName.trim();
    }

    public void changePasswordHash(String newHash) {
        this.passwordHash = newHash;
    }

    public void changePhoto(String newPhotoPath) {
        this.photoPath = newPhotoPath;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getName() { return name; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public String getPhotoPath() { return photoPath; }
}
