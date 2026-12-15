package org.delcom.ifs25009springbootplantcare.usecase;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;

public class AuthUseCase {
    private final java.util.Random random = new java.util.Random();
    private final IUserRepository users;
    private final IPasswordHasher hasher;

    public AuthUseCase(IUserRepository users, IPasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public User register(String username, String password, String fullName) {
        return create(username, password, fullName, User.Role.USER);
    }

    public User seedAdmin(String username, String password, String fullName) {
        return users.findByUsername(username).orElseGet(() -> create(username, password, fullName, User.Role.ADMIN));
    }

    public User login(String username, String password) {
        return users.findByUsername(username)
                .filter(u -> password != null && hasher.matches(password, u.passwordHash()))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
    }

    private User create(String username, String password, String fullName, User.Role role) {
        if (username == null) {
            throw new ValidationException("Username dan nama lengkap wajib diisi");
        }
        if (username.isBlank()) {
            throw new ValidationException("Username dan nama lengkap wajib diisi");
        }
        if (fullName == null) {
            throw new ValidationException("Username dan nama lengkap wajib diisi");
        }
        if (fullName.isBlank()) {
            throw new ValidationException("Username dan nama lengkap wajib diisi");
        }
        if (!validPassword(password)) {
            throw new ValidationException("Password minimal 8 karakter");
        }
        if (users.findByUsername(username).isPresent()) {
            throw new ValidationException("Username sudah dipakai");
        }
        return users.save(new User(null, username, hasher.hash(password), fullName, role, null));
    }

    private boolean validPassword(String password) {
        if (password == null) {
            return false;
        }
        return password.length() >= 8;
    }
}