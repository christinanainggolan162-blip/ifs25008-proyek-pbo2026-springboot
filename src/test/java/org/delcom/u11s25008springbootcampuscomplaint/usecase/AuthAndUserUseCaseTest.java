package org.delcom.u11s25008springbootcampuscomplaint.usecase;

import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.InMemoryUserRepository;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.security.BCryptPasswordHasher;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Role;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AccessDeniedException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.EntityNotFoundException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthAndUserUseCaseTest {

    private InMemoryUserRepository repo;
    private BCryptPasswordHasher hasher;
    private AuthUseCase auth;
    private UserUseCase users;

    @BeforeEach
    void setUp() throws Exception {
        repo = new InMemoryUserRepository();
        hasher = new BCryptPasswordHasher(4);
        auth = new AuthUseCase(repo, hasher);
        users = new UserUseCase(repo, hasher);
    }

    private String msg(org.junit.jupiter.api.function.Executable e) {
        return assertThrows(ValidationException.class, e).getMessage();
    }

    @Test
    void registerValidasi() throws Exception {
        assertTrue(msg(() -> auth.register(null, "N", "password1")).startsWith("Username"));
        assertTrue(msg(() -> auth.register("a b", "N", "password1")).startsWith("Username"));
        assertEquals("Nama lengkap tidak boleh kosong", msg(() -> auth.register("budi", " ", "password1")));
        assertEquals("Password minimal 8 karakter", msg(() -> auth.register("budi", "Budi", null)));
        assertEquals("Password minimal 8 karakter", msg(() -> auth.register("budi", "Budi", "1234567")));
        User u = auth.register(" budi ", " Budi S ", "12345678");
        assertEquals("budi", u.getUsername());
        assertEquals("Budi S", u.getName());
        assertEquals(Role.USER, u.getRole());
        assertTrue(u.getPasswordHash().startsWith("$2"));
        assertNotEquals("12345678", u.getPasswordHash());
        assertEquals("Username sudah dipakai", msg(() -> auth.register("BUDI", "Lain", "12345678")));
    }

    @Test
    void login() throws Exception {
        auth.register("budi", "Budi", "12345678");
        assertEquals("Username wajib diisi", msg(() -> auth.login(null, "x")));
        assertEquals("Username wajib diisi", msg(() -> auth.login(" ", "x")));
        assertEquals("Password wajib diisi", msg(() -> auth.login("budi", null)));
        assertEquals("Password wajib diisi", msg(() -> auth.login("budi", "")));
        assertEquals("Username atau password salah", msg(() -> auth.login("budi", "salahsalah")));
        assertEquals("Username atau password salah", msg(() -> auth.login("tidakada", "12345678")));
        assertEquals("budi", auth.login(" budi ", "12345678").getUsername());
    }

    @Test
    void seedAdmin() throws Exception {
        assertNull(auth.seedAdmin(null, "x"));
        assertNull(auth.seedAdmin(" ", "x"));
        assertNull(auth.seedAdmin("admin", null));
        assertNull(auth.seedAdmin("admin", " "));
        User a = auth.seedAdmin("admin", "Rahasia123");
        assertTrue(a.isAdmin());
        assertTrue(a.getId() > 0);
        User lagi = auth.seedAdmin("admin", "Rahasia123");
        assertEquals(a.getId(), lagi.getId());
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void daftarPengguna() throws Exception {
        User admin = auth.seedAdmin("admin", "Rahasia123");
        User budi = repo.save(new User(0, "budi", "Budi", "h", Role.USER, null));
        assertThrows(AccessDeniedException.class, () -> users.listUsers(null));
        assertThrows(AccessDeniedException.class, () -> users.listUsers(budi));
        assertEquals(2, users.listUsers(admin).size());
        assertEquals(admin.getId(), users.listUsers(admin).get(0).getId());
    }

    @Test
    void profil() throws Exception {
        User budi = auth.register("budi", "Budi", "12345678");
        assertEquals("Budi", users.get(budi.getId()).getName());
        assertThrows(EntityNotFoundException.class, () -> users.get(99));

        assertEquals("Baru", users.updateProfile(budi.getId(), "Baru", null).getName());
        assertEquals("Baru2", users.updateProfile(budi.getId(), "Baru2", "").getName());
        assertThrows(ValidationException.class, () -> users.updateProfile(budi.getId(), " ", null));
        assertEquals("Password minimal 8 karakter",
                assertThrows(ValidationException.class, () -> users.updateProfile(budi.getId(), "X", "pendek")).getMessage());
        users.updateProfile(budi.getId(), "X", "passwordbaru");
        assertEquals("X", auth.login("budi", "passwordbaru").getName());
        assertEquals("f.png", users.updatePhoto(budi.getId(), "f.png").getPhotoPath());
        assertThrows(EntityNotFoundException.class, () -> users.updatePhoto(99, "f.png"));
    }
}
