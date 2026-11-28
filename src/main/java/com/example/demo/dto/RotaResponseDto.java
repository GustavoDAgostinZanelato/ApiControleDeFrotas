package com.example.demo.dto;


public record RotaResponseDto(
        Long id,
        String origem,
        String destino,
        Double distanciaKm,
        Double duracaoEstimadaHoras,
        Boolean ativa
) {}
