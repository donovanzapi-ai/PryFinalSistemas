package com.example.demo.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.Mensaje;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {
    List<Mensaje> findByMatchIdOrderByIdAsc(Long matchId);
}
