package com.example.demo.config;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.models.Cuenta;
import com.example.demo.models.EstatusCuenta;
import com.example.demo.models.Interes;
import com.example.demo.models.PlanSuscripcion;
import com.example.demo.models.Usuario;
import com.example.demo.repositories.CuentaRepository;
import com.example.demo.repositories.EstatusCuentaRepository;
import com.example.demo.repositories.InteresRepository;
import com.example.demo.repositories.PlanSuscripcionRepository;
import com.example.demo.repositories.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final EstatusCuentaRepository estatus;
    private final PlanSuscripcionRepository planes;
    private final InteresRepository intereses;
    private final UsuarioRepository usuarios;
    private final CuentaRepository cuentas;
    private final PasswordEncoder encoder;
    private final String adminCorreo;
    private final String adminPassword;

    public DataInitializer(EstatusCuentaRepository estatus, PlanSuscripcionRepository planes,
                           InteresRepository intereses, UsuarioRepository usuarios,
                           CuentaRepository cuentas, PasswordEncoder encoder,
                           @Value("${demo.admin.correo}") String adminCorreo,
                           @Value("${demo.admin.password:}") String adminPassword) {
        this.estatus = estatus;
        this.planes = planes;
        this.intereses = intereses;
        this.usuarios = usuarios;
        this.cuentas = cuentas;
        this.encoder = encoder;
        this.adminCorreo = adminCorreo.trim().toLowerCase();
        this.adminPassword = adminPassword;
    }

    //Datos iniciales
    @Override
    public void run(String... args) {
        if (estatus.count() == 0) {
            estatus.save(estatus("Activa", "Cuenta visible para otras personas"));
            estatus.save(estatus("Suspendida", "Cuenta bloqueada por moderación"));
            estatus.save(estatus("Interna", "Cuentas del equipo; no aparecen en Descubrir"));
        }
        if (planes.count() == 0) {
            planes.save(plan("Gratis", 0.0));
            planes.save(plan("Premium", 199.0));
        }
        if (intereses.count() == 0) {
            intereses.saveAll(List.of(
                    interes("Música", "Entretenimiento"), interes("Cine", "Entretenimiento"),
                    interes("Videojuegos", "Entretenimiento"), interes("Lectura", "Cultura"),
                    interes("Arte", "Cultura"), interes("Fotografía", "Cultura"),
                    interes("Senderismo", "Aire libre"), interes("Deportes", "Aire libre"),
                    interes("Viajes", "Aire libre"), interes("Cocina", "Estilo de vida")));
        }
        if (cuentas.findByCorreo(adminCorreo).isEmpty()) {
            String password = adminPassword.isBlank() ? UUID.randomUUID().toString() : adminPassword;
            Usuario admin = new Usuario();
            admin.setNombre("Equipo Afinidad");
            admin.setCorreo(adminCorreo);
            admin.setEdad(30);
            admin.setGenero("Otro");
            admin.setEstatusCuenta(estatus.findByNombre("Interna").orElse(null));
            admin.setPlanSuscripcion(planes.findByNombre("Premium").orElse(null));
            admin = usuarios.save(admin);
            cuentas.save(new Cuenta(adminCorreo, encoder.encode(password), "ADMIN", admin));
            if (adminPassword.isBlank()) {
                logger.warn("Cuenta ADMIN creada: {} / {} (define DEMO_ADMIN_PASSWORD para fijarla)",
                        adminCorreo, password);
            }
        }
    }

    private static EstatusCuenta estatus(String nombre, String descripcion) {
        EstatusCuenta e = new EstatusCuenta();
        e.setNombre(nombre);
        e.setDescripcion(descripcion);
        return e;
    }

    private static PlanSuscripcion plan(String nombre, double precio) {
        PlanSuscripcion p = new PlanSuscripcion();
        p.setNombre(nombre);
        p.setPrecio(precio);
        return p;
    }

    private static Interes interes(String nombre, String categoria) {
        Interes i = new Interes();
        i.setNombre(nombre);
        i.setCategoria(categoria);
        return i;
    }
}
