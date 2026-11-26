package com.example.demo.dto;

import java.util.UUID;

public record RotaResponseDto(
        UUID id,
        String origem,
        String destino,
        Double distanciaKm,
        Double duracaoEstimadaHoras,
        Boolean ativa
) {}
