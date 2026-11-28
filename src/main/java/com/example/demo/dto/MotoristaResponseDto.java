package com.example.demo.dto;

import java.time.LocalDate;

import com.example.demo.model.CategoriaCnh;

public record MotoristaResponseDto(
        Long id,
        String nome,
        String cpf,
        String cnh,
        CategoriaCnh categoriaCnh,
        LocalDate validadeCnh,
        Boolean ativo,
        LocalDate dataCadastro
) {}
