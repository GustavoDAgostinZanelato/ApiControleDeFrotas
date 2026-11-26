package com.example.demo.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.demo.model.Rota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface RotaRepository
        extends JpaRepository<Rota, UUID>, JpaSpecificationExecutor<Rota> {

    Optional<Rota> findByOrigemIgnoreCaseAndDestinoIgnoreCase(String origem, String destino);
}
