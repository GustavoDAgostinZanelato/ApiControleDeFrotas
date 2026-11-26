package com.example.demo.controller;

import java.util.UUID;

import com.example.demo.dto.RotaRequestDto;
import com.example.demo.dto.RotaResponseDto;
import com.example.demo.service.RotaService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/rotas")
public class RotaController {
    private final RotaService service;

    public RotaController(RotaService service) {
        this.service = service;
    }

    @GetMapping
    public Page<RotaResponseDto> listar(
            @RequestParam(required = false) String origem,
            @RequestParam(required = false) String destino,
            @RequestParam(required = false) Boolean ativa,
            @PageableDefault(size = 10, sort = "origem") Pageable pageable) {
        return service.listar(origem, destino, ativa, pageable);
    }

    @GetMapping("/{id}")
    public RotaResponseDto detalhar(@PathVariable UUID id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RotaResponseDto criar(@RequestBody @Valid RotaRequestDto dto) {
        return service.criar(dto);
    }

    @PutMapping("/{id}")
    public RotaResponseDto atualizar(@PathVariable UUID id,
                                     @RequestBody @Valid RotaRequestDto dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable UUID id) {
        service.remover(id);
    }
}
