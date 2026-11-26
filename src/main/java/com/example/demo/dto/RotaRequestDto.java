package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RotaRequestDto(
        @NotBlank(message = "A origem é obrigatória")
        @Size(min = 2, max = 100, message = "A origem deve ter entre 2 e 100 caracteres")
        String origem,

        @NotBlank(message = "O destino é obrigatório")
        @Size(min = 2, max = 100, message = "O destino deve ter entre 2 e 100 caracteres")
        String destino,

        @NotNull(message = "A distância em km é obrigatória")
        @Positive(message = "A distância deve ser maior que zero")
        Double distanciaKm,

        @NotNull(message = "A duração estimada em horas é obrigatória")
        @Positive(message = "A duração estimada deve ser maior que zero")
        Double duracaoEstimadaHoras,

        // Opcional: se não for informado, a rota é criada como ativa.
        Boolean ativa
) {}
