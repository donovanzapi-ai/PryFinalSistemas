package com.example.demo.models;

import jakarta.persistence.*;

@Entity
@Table(name = "cuentas")
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String correo;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String rol;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    public Cuenta() {}

    public Cuenta(String correo, String passwordHash, String rol, Usuario usuario) {
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.usuario = usuario;
    }

    public Long getId() { return id; }
    public String getCorreo() { return correo; }
    public String getPasswordHash() { return passwordHash; }
    public String getRol() { return rol; }
    public Usuario getUsuario() { return usuario; }
}
