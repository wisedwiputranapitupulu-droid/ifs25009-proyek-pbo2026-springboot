package org.delcom.ifs25009springbootplantcare.adapter.security;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
public class BCryptPasswordHasher implements IPasswordHasher {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public String hash(String raw) { return encoder.encode(raw); }
    public boolean matches(String raw, String hash) { return encoder.matches(raw, hash); }
}
