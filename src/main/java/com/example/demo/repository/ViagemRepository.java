package com.example.demo.repository;


import com.example.demo.model.Viagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ViagemRepository
        extends JpaRepository<Viagem, Long>, JpaSpecificationExecutor<Viagem> {

    // Usados para impedir a exclusão de rota, veículo ou motorista que já têm viagens.
    boolean existsByRotaId(Long rotaId);

    boolean existsByVeiculoId(Long veiculoId);

    boolean existsByMotoristaId(Long motoristaId);
}
