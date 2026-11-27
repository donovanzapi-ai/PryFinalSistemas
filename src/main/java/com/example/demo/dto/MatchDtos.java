package com.example.demo.dto;

import java.time.Instant;

import com.example.demo.dto.Dtos.UsuarioResponse;
import com.example.demo.models.Match;
import com.example.demo.models.Mensaje;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class MatchDtos {

    private MatchDtos() {
    }

    //Swipe
    public record SwipeRequest(@NotNull Long receptorId, @NotNull Boolean meGusta) {
    }

    public record SwipeResponse(boolean match, Long matchId) {
    }

    //Match
    public record MatchResponse(Long id, UsuarioResponse usuario, Instant fecha) {
        public static MatchResponse from(Match m, Long yoId) {
            var otro = m.getUsuarioA().getId().equals(yoId) ? m.getUsuarioB() : m.getUsuarioA();
            return new MatchResponse(m.getId(), UsuarioResponse.from(otro), m.getFecha());
        }
    }

    //Chat
    public record MensajeRequest(@NotBlank @Size(max = 1000) String contenido) {
    }

    public record MensajeResponse(Long id, Long emisorId, String contenido, Instant fecha) {
        public static MensajeResponse from(Mensaje m) {
            return new MensajeResponse(m.getId(), m.getEmisor().getId(), m.getContenido(), m.getFecha());
        }
    }
}
