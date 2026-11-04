package com.example.demo.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "planes_suscripcion")
public class PlanSuscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private Double precio;

    @JsonManagedReference("plan")
    @OneToMany(mappedBy = "planSuscripcion", cascade = { CascadeType.PERSIST, CascadeType.MERGE },
               fetch = FetchType.EAGER)
    private Set<Usuario> usuarios = new HashSet<>();

    public PlanSuscripcion() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }

    public Set<Usuario> getUsuarios() { return usuarios; }
    public void setUsuarios(Set<Usuario> usuarios) { this.usuarios = usuarios; }

    public void agregarUsuario(Usuario usuario) {
        usuarios.add(usuario);
        usuario.setPlanSuscripcion(this);
    }

    public void quitarUsuario(Usuario usuario) {
        usuarios.remove(usuario);
        usuario.setPlanSuscripcion(null);
    }
}