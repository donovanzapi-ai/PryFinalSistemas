package com.example.demo.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.Dtos.UsuarioResponse;
import com.example.demo.models.PlanSuscripcion;
import com.example.demo.repositories.PlanSuscripcionRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/planes-suscripcion")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Planes de suscripción", description = "Catálogo (lectura pública, escritura ADMIN)")
@SecurityRequirement(name = "bearerAuth")
public class PlanSuscripcionController {

    private final PlanSuscripcionRepository repository;

    public PlanSuscripcionController(PlanSuscripcionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @PreAuthorize("permitAll()")
    @SecurityRequirements
    @Operation(summary = "Listar planes")
    public List<PlanSuscripcion> obtenerTodos() {
        return repository.findAll();
    }

    @GetMapping("/{id}/usuarios")
    @Transactional(readOnly = true)
    @Operation(summary = "Usuarios con este plan (ADMIN)")
    public ResponseEntity<List<UsuarioResponse>> obtenerUsuarios(@PathVariable Long id) {
        return repository.findById(id)
                .map(p -> ResponseEntity.ok(p.getUsuarios().stream().map(UsuarioResponse::from).toList()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear plan")
    public ResponseEntity<PlanSuscripcion> crear(@Valid @RequestBody PlanSuscripcion elemento) {
        elemento.setId(null);
        PlanSuscripcion guardado = repository.save(elemento);
        return ResponseEntity.created(URI.create("/api/planes-suscripcion/" + guardado.getId())).body(guardado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar plan")
    public ResponseEntity<PlanSuscripcion> actualizar(@PathVariable Long id, @Valid @RequestBody PlanSuscripcion detalles) {
        return repository.findById(id).map(p -> {
            p.setNombre(detalles.getNombre());
            p.setPrecio(detalles.getPrecio());
            return ResponseEntity.ok(repository.save(p));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    @Operation(summary = "Eliminar plan", description = "409 si hay usuarios con este plan.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        var existente = repository.findById(id);
        if (existente.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (!existente.get().getUsuarios().isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
