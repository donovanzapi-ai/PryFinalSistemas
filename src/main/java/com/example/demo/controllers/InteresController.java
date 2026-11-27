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

import com.example.demo.dto.Dtos.InteresDto;
import com.example.demo.models.Interes;
import com.example.demo.repositories.InteresRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/intereses")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Intereses", description = "Catálogo de intereses (lectura pública, escritura ADMIN)")
@SecurityRequirement(name = "bearerAuth")
public class InteresController {

    private final InteresRepository repository;

    public InteresController(InteresRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @PreAuthorize("permitAll()")
    @SecurityRequirements
    @Operation(summary = "Listar intereses")
    public List<InteresDto> obtenerTodos() {
        return repository.findAll().stream().map(InteresDto::from).toList();
    }

    @PostMapping
    @Operation(summary = "Crear interés")
    public ResponseEntity<InteresDto> crear(@Valid @RequestBody InteresDto dto) {
        Interes interes = new Interes();
        interes.setNombre(dto.nombre());
        interes.setCategoria(dto.categoria());
        Interes guardado = repository.save(interes);
        return ResponseEntity.created(URI.create("/api/intereses/" + guardado.getId()))
                .body(InteresDto.from(guardado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar interés")
    public ResponseEntity<InteresDto> actualizar(@PathVariable Long id, @Valid @RequestBody InteresDto dto) {
        return repository.findById(id).map(i -> {
            i.setNombre(dto.nombre());
            i.setCategoria(dto.categoria());
            return ResponseEntity.ok(InteresDto.from(repository.save(i)));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    @Operation(summary = "Eliminar interés", description = "409 si algún usuario lo tiene asignado.")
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
