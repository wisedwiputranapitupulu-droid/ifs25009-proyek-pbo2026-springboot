package org.delcom.ifs25009springbootplantcare.domain.port;

public interface IPasswordHasher {
    String hash(String raw);
    boolean matches(String raw, String hash);
}
