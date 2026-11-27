package com.example.demo.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.Dtos.InteresDto;
import com.example.demo.dto.Dtos.PerfilRequest;
import com.example.demo.dto.Dtos.UsuarioResponse;
import com.example.demo.models.Interes;
import com.example.demo.models.Usuario;
import com.example.demo.repositories.EstatusCuentaRepository;
import com.example.demo.repositories.InteresRepository;
import com.example.demo.repositories.PlanSuscripcionRepository;
import com.example.demo.repositories.UsuarioRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
@Transactional
@PreAuthorize("isAuthenticated()")
@Tag(name = "Usuarios", description = "Perfiles, intereses (muchos a muchos), estatus y plan")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private static final String DUENO_O_ADMIN = "hasRole('ADMIN') or @seguridad.esDueno(authentication, #id)";

    private final UsuarioRepository usuarioRepository;
    private final InteresRepository interesRepository;
    private final EstatusCuentaRepository estatusCuentaRepository;
    private final PlanSuscripcionRepository planSuscripcionRepository;

    public UsuarioController(UsuarioRepository usuarioRepository,
                             InteresRepository interesRepository,
                             EstatusCuentaRepository estatusCuentaRepository,
                             PlanSuscripcionRepository planSuscripcionRepository) {
        this.usuarioRepository = usuarioRepository;
        this.interesRepository = interesRepository;
        this.estatusCuentaRepository = estatusCuentaRepository;
        this.planSuscripcionRepository = planSuscripcionRepository;
    }

    //Perfiles
    @GetMapping
    @Operation(summary = "Listar perfiles")
    public List<UsuarioResponse> obtenerUsuarios() {
        return usuarioRepository.findAll().stream().map(UsuarioResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un perfil")
    public ResponseEntity<UsuarioResponse> obtenerUsuario(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .map(u -> ResponseEntity.ok(UsuarioResponse.from(u)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @PreAuthorize(DUENO_O_ADMIN)
    @Operation(summary = "Actualizar perfil", description = "Solo el dueño de la cuenta o un ADMIN. El correo no se modifica.")
    public ResponseEntity<UsuarioResponse> actualizarPerfil(@PathVariable Long id,
                                                            @Valid @RequestBody PerfilRequest request) {
        return usuarioRepository.findById(id).map(u -> {
            u.setNombre(request.nombre().trim());
            u.setFoto(request.foto() == null || request.foto().isBlank() ? null : request.foto().trim());
            u.setBiografia(request.biografia());
            u.setEdad(request.edad());
            u.setGenero(request.genero());
            return ResponseEntity.ok(UsuarioResponse.from(usuarioRepository.save(u)));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    //Intereses
    @GetMapping("/{id}/intereses")
    @Operation(summary = "Intereses de un usuario")
    public ResponseEntity<List<InteresDto>> obtenerIntereses(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .map(u -> ResponseEntity.ok(u.getIntereses().stream().map(InteresDto::from).toList()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/intereses/{interesId}")
    @PreAuthorize(DUENO_O_ADMIN)
    @Operation(summary = "Agregar un interés al usuario", description = "Inserta una fila en usuario_intereses. Es idempotente.")
    public ResponseEntity<UsuarioResponse> agregarInteres(@PathVariable Long id, @PathVariable Long interesId) {
        Optional<Usuario> usuario = usuarioRepository.findById(id);
        Optional<Interes> interes = interesRepository.findById(interesId);
        if (usuario.isEmpty() || interes.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        usuario.get().getIntereses().add(interes.get());
        return ResponseEntity.ok(UsuarioResponse.from(usuarioRepository.save(usuario.get())));
    }

    @DeleteMapping("/{id}/intereses/{interesId}")
    @PreAuthorize(DUENO_O_ADMIN)
    @Operation(summary = "Quitar un interés del usuario")
    public ResponseEntity<Void> quitarInteres(@PathVariable Long id, @PathVariable Long interesId) {
        Optional<Usuario> usuario = usuarioRepository.findById(id);
        if (usuario.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        usuario.get().getIntereses().removeIf(i -> i.getId().equals(interesId));
        usuarioRepository.save(usuario.get());
        return ResponseEntity.noContent().build();
    }

    //Administración
    @PutMapping("/{id}/estatus-cuenta/{estatusId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Asignar estatus de cuenta (ADMIN)")
    public ResponseEntity<UsuarioResponse> asignarEstatus(@PathVariable Long id, @PathVariable Long estatusId) {
        var usuario = usuarioRepository.findById(id);
        var estatus = estatusCuentaRepository.findById(estatusId);
        if (usuario.isEmpty() || estatus.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        usuario.get().setEstatusCuenta(estatus.get());
        return ResponseEntity.ok(UsuarioResponse.from(usuarioRepository.save(usuario.get())));
    }

    @PutMapping("/{id}/plan-suscripcion/{planId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Asignar plan de suscripción (ADMIN)")
    public ResponseEntity<UsuarioResponse> asignarPlan(@PathVariable Long id, @PathVariable Long planId) {
        var usuario = usuarioRepository.findById(id);
        var plan = planSuscripcionRepository.findById(planId);
        if (usuario.isEmpty() || plan.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        usuario.get().setPlanSuscripcion(plan.get());
        return ResponseEntity.ok(UsuarioResponse.from(usuarioRepository.save(usuario.get())));
    }
}
