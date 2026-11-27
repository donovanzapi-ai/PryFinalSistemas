package com.example.demo.controllers;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.Dtos.UsuarioResponse;
import com.example.demo.dto.MatchDtos.MatchResponse;
import com.example.demo.dto.MatchDtos.SwipeRequest;
import com.example.demo.dto.MatchDtos.SwipeResponse;
import com.example.demo.models.Match;
import com.example.demo.models.Swipe;
import com.example.demo.repositories.MatchRepository;
import com.example.demo.repositories.SwipeRepository;
import com.example.demo.repositories.UsuarioRepository;
import com.example.demo.security.UsuarioActual;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matches")
@Transactional
@PreAuthorize("isAuthenticated()")
@Tag(name = "Matches", description = "Descubrir perfiles, dar Me gusta o Descartar y consultar matches")
@SecurityRequirement(name = "bearerAuth")
public class MatchController {

    private final UsuarioRepository usuarios;
    private final SwipeRepository swipes;
    private final MatchRepository matches;

    public MatchController(UsuarioRepository usuarios, SwipeRepository swipes, MatchRepository matches) {
        this.usuarios = usuarios;
        this.swipes = swipes;
        this.matches = matches;
    }

    //Descubrir
    @GetMapping("/descubrir")
    @Operation(summary = "Perfiles pendientes de swipe", description = "Solo cuentas Activas que aún no has calificado.")
    public List<UsuarioResponse> descubrir(@AuthenticationPrincipal Jwt jwt) {
        Long yo = UsuarioActual.id(jwt);
        Set<Long> vistos = new HashSet<>(swipes.idsVistosPor(yo));
        return usuarios.findAll().stream()
                .filter(u -> !u.getId().equals(yo))
                .filter(u -> !vistos.contains(u.getId()))
                .filter(u -> u.getEstatusCuenta() != null && "Activa".equals(u.getEstatusCuenta().getNombre()))
                .map(UsuarioResponse::from)
                .toList();
    }

    //Swipe
    @PostMapping("/swipe")
    @Operation(summary = "Me gusta o Descartar", description = "Si el otro usuario ya te dio Me gusta, se crea el match.")
    public ResponseEntity<SwipeResponse> swipe(@AuthenticationPrincipal Jwt jwt,
                                               @Valid @RequestBody SwipeRequest request) {
        Long yoId = UsuarioActual.id(jwt);
        Long otroId = request.receptorId();
        if (yoId.equals(otroId)) {
            return ResponseEntity.badRequest().build();
        }
        var yo = usuarios.findById(yoId);
        var otro = usuarios.findById(otroId);
        if (yo.isEmpty() || otro.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (swipes.findByEmisorIdAndReceptorId(yoId, otroId).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        swipes.save(new Swipe(yo.get(), otro.get(), request.meGusta()));

        boolean mutuo = request.meGusta() && swipes.findByEmisorIdAndReceptorId(otroId, yoId)
                .map(Swipe::isMeGusta).orElse(false);
        if (!mutuo) {
            return ResponseEntity.ok(new SwipeResponse(false, null));
        }
        Match match = matches.save(new Match(yo.get(), otro.get()));
        return ResponseEntity.ok(new SwipeResponse(true, match.getId()));
    }

    //Matches
    @GetMapping
    @Operation(summary = "Mis matches")
    public List<MatchResponse> misMatches(@AuthenticationPrincipal Jwt jwt) {
        Long yo = UsuarioActual.id(jwt);
        return matches.buscarDeUsuario(yo).stream().map(m -> MatchResponse.from(m, yo)).toList();
    }
}
