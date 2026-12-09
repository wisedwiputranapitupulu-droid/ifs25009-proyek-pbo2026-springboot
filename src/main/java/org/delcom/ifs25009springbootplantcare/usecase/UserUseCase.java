package org.delcom.ifs25009springbootplantcare.usecase;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.List;
public class UserUseCase {
    private final IUserRepository users;
    private final IPasswordHasher hasher;

    public UserUseCase(IUserRepository users, IPasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public List<User> findAll() { return users.findAll(); }

    public User get(Integer id) {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan"));
    }

    public User updateProfile(Integer id, String fullName, String newPassword, String photoPath) {
        User user = get(id);
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Nama lengkap wajib diisi");
        }
        String hash = user.passwordHash();
        if (newPassword != null && !newPassword.isEmpty()) {
            if (newPassword.length() < 8) {
                throw new ValidationException("Password minimal 8 karakter");
            }
            hash = hasher.hash(newPassword);
        }
        return users.save(new User(id, user.username(), hash, fullName, user.role(),
                photoPath == null ? user.photoPath() : photoPath));
    }
}
