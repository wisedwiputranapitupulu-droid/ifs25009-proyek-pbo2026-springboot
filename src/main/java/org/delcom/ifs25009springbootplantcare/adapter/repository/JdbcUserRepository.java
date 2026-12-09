package org.delcom.ifs25009springbootplantcare.adapter.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.*;
import java.sql.*;
import java.time.*;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.support.GeneratedKeyHolder;
public class JdbcUserRepository extends JdbcRepository<User> implements IUserRepository {
    public JdbcUserRepository(JdbcTemplate jdbc) {
        super(jdbc, "users", "username", "password_hash", "full_name", "role", "photo_path");
    }
    protected Integer id(User u) { return u.id(); }
    protected Object[] values(User u) {
        return new Object[] {u.username(), u.passwordHash(), u.fullName(), u.role().name(), u.photoPath()};
    }
    protected User map(ResultSet r) throws SQLException {
        return new User(r.getInt("id"), r.getString("username"), r.getString("password_hash"),
                r.getString("full_name"), User.Role.valueOf(r.getString("role")), r.getString("photo_path"));
    }
    public Optional<User> findByUsername(String username) { return query("WHERE username=?", username).stream().findFirst(); }
}
