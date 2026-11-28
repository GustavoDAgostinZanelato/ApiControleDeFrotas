package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.model.StatusViagem;

public record ViagemResponseDto(
        Long id,
        Double cargaKg,
        LocalDateTime dataSaida,
        LocalDateTime dataChegadaPrevista,
        LocalDateTime dataChegada,
        StatusViagem status,
        Long rotaId,
        String origem,
        String destino,
        Long veiculoId,
        String placa,
        Long motoristaId,
        String motoristaNome
) {}
