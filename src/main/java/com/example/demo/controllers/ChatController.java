package com.example.demo.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.MatchDtos.MensajeRequest;
import com.example.demo.dto.MatchDtos.MensajeResponse;
import com.example.demo.models.Mensaje;
import com.example.demo.repositories.MatchRepository;
import com.example.demo.repositories.MensajeRepository;
import com.example.demo.security.UsuarioActual;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matches/{matchId}/mensajes")
@Transactional
@PreAuthorize("isAuthenticated()")
@Tag(name = "Chat", description = "Mensajes entre usuarios con match")
@SecurityRequirement(name = "bearerAuth")
public class ChatController {

    private final MatchRepository matches;
    private final MensajeRepository mensajes;

    public ChatController(MatchRepository matches, MensajeRepository mensajes) {
        this.matches = matches;
        this.mensajes = mensajes;
    }

    //Historial
    @GetMapping
    @Operation(summary = "Mensajes del match", description = "Solo los dos usuarios del match.")
    public ResponseEntity<List<MensajeResponse>> listar(@PathVariable Long matchId,
                                                        @AuthenticationPrincipal Jwt jwt) {
        var match = matches.findById(matchId);
        if (match.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (!match.get().incluye(UsuarioActual.id(jwt))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(mensajes.findByMatchIdOrderByIdAsc(matchId).stream()
                .map(MensajeResponse::from).toList());
    }

    //Enviar
    @PostMapping
    @Operation(summary = "Enviar mensaje", description = "Solo los dos usuarios del match.")
    public ResponseEntity<MensajeResponse> enviar(@PathVariable Long matchId,
                                                  @AuthenticationPrincipal Jwt jwt,
                                                  @Valid @RequestBody MensajeRequest request) {
        Long yo = UsuarioActual.id(jwt);
        var match = matches.findById(matchId);
        if (match.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (!match.get().incluye(yo)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        var emisor = match.get().getUsuarioA().getId().equals(yo)
                ? match.get().getUsuarioA() : match.get().getUsuarioB();
        Mensaje guardado = mensajes.save(new Mensaje(match.get(), emisor, request.contenido().trim()));
        return ResponseEntity.created(URI.create("/api/matches/" + matchId + "/mensajes/" + guardado.getId()))
                .body(MensajeResponse.from(guardado));
    }
}
