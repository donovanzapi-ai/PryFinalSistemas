package com.example.demo.models;

import java.time.Instant;

import jakarta.persistence.*;

@Entity
@Table(name = "swipes", uniqueConstraints = @UniqueConstraint(columnNames = {"emisor_id", "receptor_id"}))
public class Swipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "emisor_id", nullable = false)
    private Usuario emisor;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "receptor_id", nullable = false)
    private Usuario receptor;

    @Column(nullable = false)
    private boolean meGusta;

    @Column(nullable = false)
    private Instant fecha = Instant.now();

    public Swipe() {}

    public Swipe(Usuario emisor, Usuario receptor, boolean meGusta) {
        this.emisor = emisor;
        this.receptor = receptor;
        this.meGusta = meGusta;
    }

    public Long getId() { return id; }
    public Usuario getEmisor() { return emisor; }
    public Usuario getReceptor() { return receptor; }
    public boolean isMeGusta() { return meGusta; }
    public Instant getFecha() { return fecha; }
}
