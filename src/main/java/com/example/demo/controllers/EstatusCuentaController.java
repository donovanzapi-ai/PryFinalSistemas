package com.example.demo.controllers;

import com.example.demo.models.EstatusCuenta;
import com.example.demo.models.Usuario;
import com.example.demo.repositories.EstatusCuentaRepository;
import com.example.demo.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/estatus-cuenta")
public class EstatusCuentaController {

    @Autowired
    private EstatusCuentaRepository repository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping
    public List<EstatusCuenta> obtenerTodos() {
        return repository.findAll();
    }

    @GetMapping("/{id}/usuarios")
    public ResponseEntity<Set<Usuario>> obtenerUsuarios(@PathVariable Long id) {
        return repository.findById(id)
                .map(estatus -> ResponseEntity.ok(estatus.getUsuarios()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/usuarios")
    public ResponseEntity<Usuario> crearUsuario(@PathVariable Long id, @RequestBody Usuario usuario) {
        Optional<EstatusCuenta> estatus = repository.findById(id);
        if (estatus.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        usuario.setId(null);
        usuario.setEstatusCuenta(estatus.get());
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRepository.save(usuario));
    }

    @PostMapping
    public EstatusCuenta crear(@RequestBody EstatusCuenta elemento) {
        if (elemento.getDescripcion() == null || elemento.getDescripcion().isEmpty()) {
            elemento.setDescripcion("Estatus asignado al perfil del usuario ratilla");
        }
        return repository.save(elemento);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EstatusCuenta> actualizar(@PathVariable Long id, @RequestBody EstatusCuenta detalles) {
        Optional<EstatusCuenta> existente = repository.findById(id);
        if (existente.isPresent()) {
            EstatusCuenta actualizado = existente.get();
            actualizado.setNombre(detalles.getNombre());
            actualizado.setDescripcion(detalles.getDescripcion());
            return ResponseEntity.ok(repository.save(actualizado));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Optional<EstatusCuenta> existente = repository.findById(id);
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