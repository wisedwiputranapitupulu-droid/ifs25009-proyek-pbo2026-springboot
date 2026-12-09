package org.delcom.ifs25009springbootplantcare.domain.entity;

public record User(Integer id, String username, String passwordHash, String fullName, Role role, String photoPath) {
    public enum Role { ADMIN, USER }
}
