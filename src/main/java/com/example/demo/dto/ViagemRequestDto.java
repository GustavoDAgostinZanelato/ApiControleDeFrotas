package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.model.StatusViagem;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ViagemRequestDto(
        @NotNull(message = "A rota é obrigatória")
        Long rotaId,

        @NotNull(message = "O veículo é obrigatório")
        Long veiculoId,

        @NotNull(message = "O motorista é obrigatório")
        Long motoristaId,

        @NotNull(message = "A carga em kg é obrigatória")
        @Positive(message = "A carga deve ser maior que zero")
        Double cargaKg,

        @NotNull(message = "A data de saída é obrigatória")
        LocalDateTime dataSaida,

        @NotNull(message = "A data de chegada prevista é obrigatória")
        LocalDateTime dataChegadaPrevista,

        // Opcional: chegada real, só aceita em viagem CONCLUIDA.
        LocalDateTime dataChegada,

        // Opcional: se não for informado, a viagem é criada como AGENDADA.
        StatusViagem status
) {}
