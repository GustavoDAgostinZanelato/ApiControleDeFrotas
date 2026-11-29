package com.example.demo.controller;

import com.example.demo.dto.VeiculoRequestDto;
import com.example.demo.dto.VeiculoResponseDto;
import com.example.demo.model.StatusVeiculo;
import com.example.demo.service.VeiculoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/veiculos")
@Tag(name = "Veículos", description = "Cadastro dos veículos da frota")
public class VeiculoController {
    private final VeiculoService service;

    public VeiculoController(VeiculoService service) {
        this.service = service;
    }

    @Operation(summary = "Lista veículos",
            description = "Lista paginada (page, size, sort), com filtros opcionais por placa, modelo e status. Ordenação padrão: placa. O ETag é gerado a partir do hash dos dados retornados. Se o cliente enviar If-None-Match com o ETag atual, a resposta será 304 (sem corpo).")
    @ApiResponse(responseCode = "200", description = "Página de veículos")
    @ApiResponse(responseCode = "400", description = "Parâmetro inválido (ex.: status inexistente ou sort por campo inexistente)")
    @Parameter(in = ParameterIn.HEADER, name = "If-None-Match", required = false,
            description = "ETag recebido na leitura anterior (com as aspas). Se o dado não mudou, a resposta é 304 sem corpo.")
    @GetMapping
    @ApiResponse(responseCode = "304", description = "Não modificado: If-None-Match igual ao ETag atual (sem corpo)")
    public Page<VeiculoResponseDto> listar(
            @Parameter(description = "Parte da placa (sem diferenciar maiúsculas)")
            @RequestParam(required = false) String placa,
            @Parameter(description = "Parte do modelo (sem diferenciar maiúsculas)")
            @RequestParam(required = false) String modelo,
            @Parameter(description = "Situação do veículo")
            @RequestParam(required = false) StatusVeiculo status,
            @PageableDefault(size = 10, sort = "placa") Pageable pageable) {
        return service.listar(placa, modelo, status, pageable);
    }

    @Operation(summary = "Busca um veículo pelo id")
    @ApiResponse(responseCode = "200", description = "Veículo encontrado")
    @ApiResponse(responseCode = "400", description = "Id inválido (não numérico)")
    @ApiResponse(responseCode = "304", description = "Não modificado: If-None-Match igual ao ETag atual (sem corpo)")
    @ApiResponse(responseCode = "404", description = "Veículo não existe")
    @Parameter(in = ParameterIn.HEADER, name = "If-None-Match", required = false,
            description = "ETag recebido na leitura anterior (com as aspas). Se o dado não mudou, a resposta é 304 sem corpo.")
    @GetMapping("/{id}")
    public VeiculoResponseDto detalhar(
            @Parameter(description = "Id do veículo") @PathVariable Long id) {
        return service.buscar(id);
    }

    @Operation(summary = "Cadastra um veículo",
            description = "Cria um novo veículo. O id é gerado automaticamente pelo banco: não informe o id no corpo. Sem 'status', o veículo nasce DISPONIVEL.")
    @ApiResponse(responseCode = "201", description = "Veículo criado")
    @ApiResponse(responseCode = "400", description = "Campos obrigatórios ausentes ou em formato inválido")
    @ApiResponse(responseCode = "409", description = "Placa já cadastrada")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VeiculoResponseDto criar(@RequestBody @Valid VeiculoRequestDto dto) {
        return service.criar(dto);
    }

    @Operation(summary = "Atualiza um veículo existente",
            description = "Substitui os dados do veículo indicado pelo id da URL. O veículo precisa existir; para cadastrar um novo, use POST. O 'status' só é alterado se for informado.")
    @ApiResponse(responseCode = "200", description = "Veículo atualizado")
    @ApiResponse(responseCode = "400", description = "Campos ausentes ou em formato inválido")
    @ApiResponse(responseCode = "404", description = "Veículo não existe")
    @ApiResponse(responseCode = "409", description = "Placa já pertence a outro veículo")
    @PutMapping("/{id}")
    public VeiculoResponseDto atualizar(
            @Parameter(description = "Id do veículo a atualizar") @PathVariable Long id,
            @RequestBody @Valid VeiculoRequestDto dto) {
        return service.atualizar(id, dto);
    }

    @Operation(summary = "Exclui um veículo")
    @ApiResponse(responseCode = "204", description = "Veículo excluído")
    @ApiResponse(responseCode = "404", description = "Veículo não existe")
    @ApiResponse(responseCode = "409", description = "Veículo possui viagens e não pode ser excluído")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@Parameter(description = "Id do veículo") @PathVariable Long id) {
        service.remover(id);
    }
}
