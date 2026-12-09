package org.delcom.ifs25009springbootplantcare.framework.auth;

import java.util.Optional;
import org.delcom.ifs25009springbootplantcare.usecase.UserUseCase;
import org.springframework.stereotype.Component;

/** Menghubungkan AuthSession dengan use case user untuk memulihkan login dari cookie. */
@Component
public class RememberMeInitializer {
    public RememberMeInitializer(UserUseCase users) {
        AuthSession.setUserLookup(id -> {
            try {
                return Optional.of(users.get(id));
            } catch (RuntimeException e) {
                return Optional.empty();
            }
        });
    }
}
