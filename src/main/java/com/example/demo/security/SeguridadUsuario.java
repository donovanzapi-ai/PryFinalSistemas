package com.example.demo.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component("seguridad")
public class SeguridadUsuario {

    public boolean esDueno(Authentication auth, Long usuarioId) {
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            Object uid = jwt.getClaim("uid");
            return uid != null && String.valueOf(usuarioId).equals(String.valueOf(uid));
        }
        return false;
    }
}
