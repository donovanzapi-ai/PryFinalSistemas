package com.example.demo.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.models.EstatusCuenta;

@Repository
public interface EstatusCuentaRepository extends JpaRepository<EstatusCuenta, Long> {
    Optional<EstatusCuenta> findByNombre(String nombre);
}
