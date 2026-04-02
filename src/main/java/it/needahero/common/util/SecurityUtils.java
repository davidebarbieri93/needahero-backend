package it.needahero.common.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static String getKeycloakId() {
        return getJwt().getSubject();
    }

    public static Jwt getJwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Jwt) auth.getPrincipal();
    }

    public static String getEmail() {
        return getJwt().getClaimAsString("email");
    }

    public static String getFirstName() {
        return getJwt().getClaimAsString("given_name");
    }

    public static String getLastName() {
        return getJwt().getClaimAsString("family_name");
    }
}
