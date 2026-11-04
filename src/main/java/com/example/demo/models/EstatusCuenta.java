package com.example.demo.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "estatus_cuenta")
public class EstatusCuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String descripcion;

    @JsonManagedReference("estatus")
    @OneToMany(mappedBy = "estatusCuenta", cascade = { CascadeType.PERSIST, CascadeType.MERGE },
               fetch = FetchType.EAGER)
    private Set<Usuario> usuarios = new HashSet<>();

    public EstatusCuenta() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Set<Usuario> getUsuarios() { return usuarios; }
    public void setUsuarios(Set<Usuario> usuarios) { this.usuarios = usuarios; }

    public void agregarUsuario(Usuario usuario) {
        usuarios.add(usuario);
        usuario.setEstatusCuenta(this);
    }

    public void quitarUsuario(Usuario usuario) {
        usuarios.remove(usuario);
        usuario.setEstatusCuenta(null);
    }
}