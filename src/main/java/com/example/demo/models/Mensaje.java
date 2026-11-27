package com.example.demo.models;

import java.time.Instant;

import jakarta.persistence.*;

@Entity
@Table(name = "mensajes")
public class Mensaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "emisor_id", nullable = false)
    private Usuario emisor;

    @Column(nullable = false, length = 1000)
    private String contenido;

    @Column(nullable = false)
    private Instant fecha = Instant.now();

    public Mensaje() {}

    public Mensaje(Match match, Usuario emisor, String contenido) {
        this.match = match;
        this.emisor = emisor;
        this.contenido = contenido;
    }

    public Long getId() { return id; }
    public Match getMatch() { return match; }
    public Usuario getEmisor() { return emisor; }
    public String getContenido() { return contenido; }
    public Instant getFecha() { return fecha; }
}
