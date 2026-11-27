package com.example.demo.dto;

import java.util.Comparator;
import java.util.List;

import com.example.demo.models.Interes;
import com.example.demo.models.Usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class Dtos {

    private Dtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Email String correo,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotNull @Min(18) @Max(120) Integer edad,
            @NotBlank String genero) {
    }

    public record LoginRequest(@NotBlank @Email String correo, @NotBlank String password) {
    }

    public record AuthResponse(String accessToken, String tokenType, Long usuarioId, String rol) {
    }

    public record PerfilRequest(
            @NotBlank @Size(max = 100) String nombre,
            @Size(max = 500) String foto,
            @Size(max = 500) String biografia,
            @NotNull @Min(18) @Max(120) Integer edad,
            @NotBlank String genero) {
    }

    public record InteresDto(Long id, @NotBlank String nombre, String categoria) {
        public static InteresDto from(Interes i) {
            return new InteresDto(i.getId(), i.getNombre(), i.getCategoria());
        }
    }

    public record UsuarioResponse(
            Long id,
            String nombre,
            String foto,
            String biografia,
            Integer edad,
            String genero,
            String estatusCuenta,
            String planSuscripcion,
            List<InteresDto> intereses) {

        public static UsuarioResponse from(Usuario u) {
            return new UsuarioResponse(
                    u.getId(),
                    u.getNombre(),
                    u.getFoto(),
                    u.getBiografia(),
                    u.getEdad(),
                    u.getGenero(),
                    u.getEstatusCuenta() != null ? u.getEstatusCuenta().getNombre() : null,
                    u.getPlanSuscripcion() != null ? u.getPlanSuscripcion().getNombre() : null,
                    u.getIntereses().stream()
                            .map(InteresDto::from)
                            .sorted(Comparator.comparing(InteresDto::nombre))
                            .toList());
        }
    }
}
