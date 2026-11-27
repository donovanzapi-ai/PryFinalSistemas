package com.example.demo.models;

import java.time.Instant;

import jakarta.persistence.*;

@Entity
@Table(name = "matches", uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_a_id", "usuario_b_id"}))
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_a_id", nullable = false)
    private Usuario usuarioA;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_b_id", nullable = false)
    private Usuario usuarioB;

    @Column(nullable = false)
    private Instant fecha = Instant.now();

    public Match() {}

    public Match(Usuario u1, Usuario u2) {
        boolean orden = u1.getId() < u2.getId();
        this.usuarioA = orden ? u1 : u2;
        this.usuarioB = orden ? u2 : u1;
    }

    public boolean incluye(Long usuarioId) {
        return usuarioA.getId().equals(usuarioId) || usuarioB.getId().equals(usuarioId);
    }

    public Long getId() { return id; }
    public Usuario getUsuarioA() { return usuarioA; }
    public Usuario getUsuarioB() { return usuarioB; }
    public Instant getFecha() { return fecha; }
}
