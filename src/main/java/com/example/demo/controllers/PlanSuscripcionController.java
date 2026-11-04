package com.example.demo.controllers;

import com.example.demo.models.PlanSuscripcion;
import com.example.demo.models.Usuario;
import com.example.demo.repositories.PlanSuscripcionRepository;
import com.example.demo.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/planes-suscripcion")
public class PlanSuscripcionController {

    @Autowired
    private PlanSuscripcionRepository repository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping
    public List<PlanSuscripcion> obtenerTodos() {
        return repository.findAll();
    }

    @GetMapping("/{id}/usuarios")
    public ResponseEntity<Set<Usuario>> obtenerUsuarios(@PathVariable Long id) {
        return repository.findById(id)
                .map(plan -> ResponseEntity.ok(plan.getUsuarios()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/usuarios")
    public ResponseEntity<Usuario> crearUsuario(@PathVariable Long id, @RequestBody Usuario usuario) {
        Optional<PlanSuscripcion> plan = repository.findById(id);
        if (plan.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        usuario.setId(null);
        usuario.setPlanSuscripcion(plan.get());
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRepository.save(usuario));
    }

    @PostMapping
    public PlanSuscripcion crear(@RequestBody PlanSuscripcion elemento) {
        return repository.save(elemento);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlanSuscripcion> actualizar(@PathVariable Long id, @RequestBody PlanSuscripcion detalles) {
        Optional<PlanSuscripcion> existente = repository.findById(id);
        if (existente.isPresent()) {
            PlanSuscripcion actualizado = existente.get();
            actualizado.setNombre(detalles.getNombre());
            actualizado.setPrecio(detalles.getPrecio());
            return ResponseEntity.ok(repository.save(actualizado));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Optional<PlanSuscripcion> existente = repository.findById(id);
        if (existente.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (!existente.get().getUsuarios().isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        repository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}