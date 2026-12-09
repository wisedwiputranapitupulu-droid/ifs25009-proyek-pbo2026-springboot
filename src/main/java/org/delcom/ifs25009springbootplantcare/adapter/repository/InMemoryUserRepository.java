package org.delcom.ifs25009springbootplantcare.adapter.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.*;
public class InMemoryUserRepository extends InMemoryRepository<User> implements IUserRepository {
    public InMemoryUserRepository() {
        super(User::id, (u, id) -> new User(id, u.username(), u.passwordHash(), u.fullName(), u.role(), u.photoPath()));
    }
    public Optional<User> findByUsername(String name) { return findAll().stream().filter(u -> u.username().equals(name)).findFirst(); }
}
