package com.example.demo.controllers;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.Dtos.AuthResponse;
import com.example.demo.dto.Dtos.LoginRequest;
import com.example.demo.dto.Dtos.RegisterRequest;
import com.example.demo.dto.Dtos.UsuarioResponse;
import com.example.demo.models.Cuenta;
import com.example.demo.models.Usuario;
import com.example.demo.repositories.CuentaRepository;
import com.example.demo.repositories.EstatusCuentaRepository;
import com.example.demo.repositories.PlanSuscripcionRepository;
import com.example.demo.repositories.UsuarioRepository;
import com.example.demo.service.JwtTokenService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión (emite un JWT Bearer)")
public class AuthController {

    private final UsuarioRepository usuarios;
    private final CuentaRepository cuentas;
    private final EstatusCuentaRepository estatus;
    private final PlanSuscripcionRepository planes;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwt;

    public AuthController(UsuarioRepository usuarios, CuentaRepository cuentas,
                          EstatusCuentaRepository estatus, PlanSuscripcionRepository planes,
                          PasswordEncoder encoder, AuthenticationManager authenticationManager,
                          JwtTokenService jwt) {
        this.usuarios = usuarios;
        this.cuentas = cuentas;
        this.estatus = estatus;
        this.planes = planes;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwt = jwt;
    }

    //Registro
    @PostMapping("/register")
    @Transactional
    @Operation(summary = "Crear cuenta y perfil",
            description = "Siempre crea el rol USER (se ignora cualquier rol enviado). Estatus inicial: Activa; plan: Gratis.")
    public ResponseEntity<UsuarioResponse> register(@Valid @RequestBody RegisterRequest request) {
        String correo = request.correo().trim().toLowerCase();
        if (cuentas.findByCorreo(correo).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setCorreo(correo);
        usuario.setEdad(request.edad());
        usuario.setGenero(request.genero());
        usuario.setEstatusCuenta(estatus.findByNombre("Activa").orElse(null));
        usuario.setPlanSuscripcion(planes.findByNombre("Gratis").orElse(null));
        usuario = usuarios.save(usuario);

        cuentas.save(new Cuenta(correo, encoder.encode(request.password()), "USER", usuario));

        return ResponseEntity.created(URI.create("/api/usuarios/" + usuario.getId()))
                .body(UsuarioResponse.from(usuario));
    }

    //Login
    @PostMapping("/login")
    @Transactional(readOnly = true)
    @Operation(summary = "Iniciar sesión", description = "Devuelve accessToken (JWT HS256, 1 hora) para el encabezado Authorization: Bearer.")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        String correo = request.correo().trim().toLowerCase();
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(correo, request.password()));
            Cuenta cuenta = cuentas.findByCorreo(correo).orElseThrow();
            Long usuarioId = cuenta.getUsuario().getId();
            String token = jwt.crearToken(auth, usuarioId);
            return ResponseEntity.ok(new AuthResponse(token, "Bearer", usuarioId, cuenta.getRol()));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
