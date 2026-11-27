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
import com.example.demo.models.EstatusCuenta;
import com.example.demo.repositories.EstatusCuentaRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/estatus-cuenta")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Estatus de cuenta", description = "Catálogo (lectura pública, escritura ADMIN)")
@SecurityRequirement(name = "bearerAuth")
public class EstatusCuentaController {

    private final EstatusCuentaRepository repository;

    public EstatusCuentaController(EstatusCuentaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @PreAuthorize("permitAll()")
    @SecurityRequirements
    @Operation(summary = "Listar estatus")
    public List<EstatusCuenta> obtenerTodos() {
        return repository.findAll();
    }

    @GetMapping("/{id}/usuarios")
    @Transactional(readOnly = true)
    @Operation(summary = "Usuarios con este estatus (ADMIN)")
    public ResponseEntity<List<UsuarioResponse>> obtenerUsuarios(@PathVariable Long id) {
        return repository.findById(id)
                .map(e -> ResponseEntity.ok(e.getUsuarios().stream().map(UsuarioResponse::from).toList()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear estatus")
    public ResponseEntity<EstatusCuenta> crear(@Valid @RequestBody EstatusCuenta elemento) {
        elemento.setId(null);
        if (elemento.getDescripcion() == null || elemento.getDescripcion().isBlank()) {
            elemento.setDescripcion("Estatus asignado al perfil del usuario");
        }
        EstatusCuenta guardado = repository.save(elemento);
        return ResponseEntity.created(URI.create("/api/estatus-cuenta/" + guardado.getId())).body(guardado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar estatus")
    public ResponseEntity<EstatusCuenta> actualizar(@PathVariable Long id, @Valid @RequestBody EstatusCuenta detalles) {
        return repository.findById(id).map(e -> {
            e.setNombre(detalles.getNombre());
            e.setDescripcion(detalles.getDescripcion());
            return ResponseEntity.ok(repository.save(e));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    @Operation(summary = "Eliminar estatus", description = "409 si hay usuarios con este estatus.")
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
