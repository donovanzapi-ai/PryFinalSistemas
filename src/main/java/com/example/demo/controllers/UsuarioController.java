package com.example.demo.controllers;

import com.example.demo.models.EstatusCuenta;
import com.example.demo.models.PlanSuscripcion;
import com.example.demo.models.Usuario;
import com.example.demo.repositories.EstatusCuentaRepository;
import com.example.demo.repositories.PlanSuscripcionRepository;
import com.example.demo.repositories.UsuarioRepository;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final EstatusCuentaRepository estatusCuentaRepository;
    private final PlanSuscripcionRepository planSuscripcionRepository;

    public UsuarioController(UsuarioRepository usuarioRepository,
                             EstatusCuentaRepository estatusCuentaRepository,
                             PlanSuscripcionRepository planSuscripcionRepository) {
        this.usuarioRepository = usuarioRepository;
        this.estatusCuentaRepository = estatusCuentaRepository;
        this.planSuscripcionRepository = planSuscripcionRepository;
    }

    @GetMapping
    public List<Usuario> obtenerUsuarios() {
        return usuarioRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtenerUsuario(@PathVariable Long id) {
        Optional<Usuario> usuario = usuarioRepository.findById(id);
        return usuario.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Usuario> crearUsuario(@RequestBody Usuario usuario) {
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(usuarioGuardado.getId())
                .toUri();
        return ResponseEntity.created(ubicacion).body(usuarioGuardado);
    }

    @PutMapping("/{id}/estatus-cuenta/{estatusId}")
    public ResponseEntity<Usuario> asignarEstatus(@PathVariable Long id, @PathVariable Long estatusId) {
        Optional<Usuario> usuario = usuarioRepository.findById(id);
        Optional<EstatusCuenta> estatus = estatusCuentaRepository.findById(estatusId);
        if (usuario.isEmpty() || estatus.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        usuario.get().setEstatusCuenta(estatus.get());
        return ResponseEntity.ok(usuarioRepository.save(usuario.get()));
    }

    @PutMapping("/{id}/plan-suscripcion/{planId}")
    public ResponseEntity<Usuario> asignarPlan(@PathVariable Long id, @PathVariable Long planId) {
        Optional<Usuario> usuario = usuarioRepository.findById(id);
        Optional<PlanSuscripcion> plan = planSuscripcionRepository.findById(planId);
        if (usuario.isEmpty() || plan.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        usuario.get().setPlanSuscripcion(plan.get());
        return ResponseEntity.ok(usuarioRepository.save(usuario.get()));
    }
}