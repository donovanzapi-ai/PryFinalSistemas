package com.example.demo.security;

import org.springframework.security.oauth2.jwt.Jwt;

public final class UsuarioActual {

    private UsuarioActual() {
    }

    public static Long id(Jwt jwt) {
        return ((Number) jwt.getClaim("uid")).longValue();
    }
}
