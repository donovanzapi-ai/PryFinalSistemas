package com.example.demo.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.models.Match;

public interface MatchRepository extends JpaRepository<Match, Long> {

    @Query("select m from Match m where m.usuarioA.id = :id or m.usuarioB.id = :id order by m.fecha desc")
    List<Match> buscarDeUsuario(@Param("id") Long id);
}
