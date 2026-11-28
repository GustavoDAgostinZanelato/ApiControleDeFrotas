package com.example.demo.controller;

import com.example.demo.dto.RotaRequestDto;
import com.example.demo.dto.RotaResponseDto;
import com.example.demo.service.RotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/rotas")
@Tag(name = "Rotas", description = "Trajetos cadastrados entre dois pontos, reutilizados pelas viagens")
public class RotaController {
    private final RotaService service;

    public RotaController(RotaService service) {
        this.service = service;
    }

    @Operation(summary = "Lista rotas",
            description = "Lista paginada (page, size, sort), com filtros opcionais por origem, destino e situação. Ordenação padrão: origem.")
    @ApiResponse(responseCode = "200", description = "Página de rotas")
    @ApiResponse(responseCode = "400", description = "Parâmetro inválido (ex.: sort por campo inexistente)")
    @GetMapping
    public Page<RotaResponseDto> listar(
            @Parameter(description = "Parte da origem (sem diferenciar maiúsculas)")
            @RequestParam(required = false) String origem,
            @Parameter(description = "Parte do destino (sem diferenciar maiúsculas)")
            @RequestParam(required = false) String destino,
            @Parameter(description = "true = só ativas; false = só inativas")
            @RequestParam(required = false) Boolean ativa,
            @PageableDefault(size = 10, sort = "origem") Pageable pageable) {
        return service.listar(origem, destino, ativa, pageable);
    }

    @Operation(summary = "Busca uma rota pelo id")
    @ApiResponse(responseCode = "200", description = "Rota encontrada")
    @ApiResponse(responseCode = "400", description = "Id inválido (não numérico)")
    @ApiResponse(responseCode = "404", description = "Rota não existe")
    @GetMapping("/{id}")
    public RotaResponseDto detalhar(
            @Parameter(description = "Id da rota") @PathVariable Long id) {
        return service.buscar(id);
    }

    @Operation(summary = "Cadastra uma rota",
            description = "Cria uma nova rota. O id é gerado automaticamente pelo banco: não informe o id no corpo. Sem 'ativa', a rota nasce ativa.")
    @ApiResponse(responseCode = "201", description = "Rota criada")
    @ApiResponse(responseCode = "400", description = "Campos obrigatórios ausentes ou em formato inválido")
    @ApiResponse(responseCode = "409", description = "Já existe uma rota com a mesma origem e destino")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RotaResponseDto criar(@RequestBody @Valid RotaRequestDto dto) {
        return service.criar(dto);
    }

    @Operation(summary = "Atualiza uma rota existente",
            description = "Substitui os dados da rota indicada pelo id da URL. A rota precisa existir; para cadastrar uma nova, use POST. O campo 'ativa' só é alterado se for informado.")
    @ApiResponse(responseCode = "200", description = "Rota atualizada")
    @ApiResponse(responseCode = "400", description = "Campos ausentes ou em formato inválido")
    @ApiResponse(responseCode = "404", description = "Rota não existe")
    @ApiResponse(responseCode = "409", description = "Origem e destino já pertencem a outra rota")
    @PutMapping("/{id}")
    public RotaResponseDto atualizar(
            @Parameter(description = "Id da rota a atualizar") @PathVariable Long id,
            @RequestBody @Valid RotaRequestDto dto) {
        return service.atualizar(id, dto);
    }

    @Operation(summary = "Exclui uma rota")
    @ApiResponse(responseCode = "204", description = "Rota excluída")
    @ApiResponse(responseCode = "404", description = "Rota não existe")
    @ApiResponse(responseCode = "409", description = "Rota possui viagens e não pode ser excluída")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@Parameter(description = "Id da rota") @PathVariable Long id) {
        service.remover(id);
    }
}
