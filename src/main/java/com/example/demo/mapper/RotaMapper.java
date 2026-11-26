package com.example.demo.mapper;

import com.example.demo.dto.RotaRequestDto;
import com.example.demo.dto.RotaResponseDto;
import com.example.demo.model.Rota;
import org.springframework.stereotype.Component;

@Component
public class RotaMapper {

    //Retorna uma entidade Rota a partir de um RotaRequestDto
    public Rota toEntity(RotaRequestDto dto) {
        Rota rota = new Rota();
        atualizar(rota, dto);
        return rota;
    }

    //Atualiza uma entidade Rota existente a partir de um RotaRequestDto
    //O campo ativa é tratado no service (valor padrão e PUT sem ativa).
    public void atualizar(Rota rota, RotaRequestDto dto) {
        rota.setOrigem(dto.origem().trim());
        rota.setDestino(dto.destino().trim());
        rota.setDistanciaKm(dto.distanciaKm());
        rota.setDuracaoEstimadaHoras(dto.duracaoEstimadaHoras());
    }

    //Retorna um RotaResponseDto a partir de uma entidade Rota
    public RotaResponseDto toDto(Rota rota) {
        return new RotaResponseDto(
                rota.getId(),
                rota.getOrigem(),
                rota.getDestino(),
                rota.getDistanciaKm(),
                rota.getDuracaoEstimadaHoras(),
                rota.getAtiva()
        );
    }
}
