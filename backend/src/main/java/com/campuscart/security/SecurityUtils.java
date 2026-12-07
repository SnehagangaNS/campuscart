package com.campuscart.security;

import com.campuscart.exception.ForbiddenException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static Optional<Long> getCurrentStudentIdOptional() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        if (auth.getPrincipal() instanceof StudentUserDetails details) {
            return Optional.of(details.getId());
        }
        return Optional.empty();
    }

    public static Long getCurrentStudentId() {
        return getCurrentStudentIdOptional()
                .orElseThrow(() -> new ForbiddenException("Authentication is required to perform this action."));
    }
}
