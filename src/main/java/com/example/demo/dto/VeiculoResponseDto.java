package com.example.demo.dto;

import java.time.LocalDate;

import com.example.demo.model.StatusVeiculo;

public record VeiculoResponseDto(
        Long id,
        String placa,
        String modelo,
        Integer anoFabricacao,
        Double capacidadeKg,
        StatusVeiculo status,
        LocalDate dataCadastro
) {}
