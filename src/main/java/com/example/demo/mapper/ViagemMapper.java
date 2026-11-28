package com.example.demo.mapper;

import com.example.demo.dto.ViagemRequestDto;
import com.example.demo.dto.ViagemResponseDto;
import com.example.demo.model.Viagem;
import org.springframework.stereotype.Component;

@Component
public class ViagemMapper {

    //Retorna uma entidade Viagem a partir de um ViagemRequestDto
    public Viagem toEntity(ViagemRequestDto dto) {
        Viagem viagem = new Viagem();
        atualizar(viagem, dto);
        return viagem;
    }

    //Atualiza uma entidade Viagem existente a partir de um ViagemRequestDto
    //Rota, veículo, motorista e status são tratados no service (precisam de busca e regras).
    public void atualizar(Viagem viagem, ViagemRequestDto dto) {
        viagem.setCargaKg(dto.cargaKg());
        viagem.setDataSaida(dto.dataSaida());
        viagem.setDataChegadaPrevista(dto.dataChegadaPrevista());
        viagem.setDataChegada(dto.dataChegada());
    }

    //Retorna um ViagemResponseDto a partir de uma entidade Viagem
    public ViagemResponseDto toDto(Viagem viagem) {
        return new ViagemResponseDto(
                viagem.getId(),
                viagem.getCargaKg(),
                viagem.getDataSaida(),
                viagem.getDataChegadaPrevista(),
                viagem.getDataChegada(),
                viagem.getStatus(),
                viagem.getRota().getId(),
                viagem.getRota().getOrigem(),
                viagem.getRota().getDestino(),
                viagem.getVeiculo().getId(),
                viagem.getVeiculo().getPlaca(),
                viagem.getMotorista().getId(),
                viagem.getMotorista().getNome()
        );
    }
}
