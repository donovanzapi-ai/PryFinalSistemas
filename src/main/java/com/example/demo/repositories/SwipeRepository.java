package com.example.demo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.models.Swipe;

public interface SwipeRepository extends JpaRepository<Swipe, Long> {
    Optional<Swipe> findByEmisorIdAndReceptorId(Long emisorId, Long receptorId);

    @Query("select s.receptor.id from Swipe s where s.emisor.id = :emisorId")
    List<Long> idsVistosPor(@Param("emisorId") Long emisorId);
}
