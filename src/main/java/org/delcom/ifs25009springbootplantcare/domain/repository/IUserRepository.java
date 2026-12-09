package org.delcom.ifs25009springbootplantcare.domain.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import java.util.Optional;
public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}
