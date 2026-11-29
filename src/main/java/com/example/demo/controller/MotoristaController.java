package com.example.demo.controller;

import com.example.demo.dto.MotoristaRequestDto;
import com.example.demo.dto.MotoristaResponseDto;
import com.example.demo.service.MotoristaService;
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
@RequestMapping("/motoristas")
@Tag(name = "Motoristas", description = "Cadastro dos motoristas da empresa")
public class MotoristaController {
    private final MotoristaService service;

    public MotoristaController(MotoristaService service) {
        this.service = service;
    }

    @Operation(summary = "Lista motoristas",
            description = "Lista paginada (page, size, sort), com filtros opcionais por nome e situação. Ordenação padrão: nome. A resposta traz ETag e Cache-Control: no-cache; com If-None-Match igual ao ETag atual, retorna 304 (sem corpo).")
    @ApiResponse(responseCode = "200", description = "Página de motoristas")
    @ApiResponse(responseCode = "400", description = "Parâmetro inválido (ex.: sort por campo inexistente)")
    @ApiResponse(responseCode = "304", description = "Não modificado: If-None-Match igual ao ETag atual (sem corpo)")
    @Parameter(in = ParameterIn.HEADER, name = "If-None-Match", required = false,
            description = "ETag recebido na leitura anterior (com as aspas). Se o dado não mudou, a resposta é 304 sem corpo.")
    @GetMapping
    public Page<MotoristaResponseDto> listar(
            @Parameter(description = "Parte do nome (sem diferenciar maiúsculas)")
            @RequestParam(required = false) String nome,
            @Parameter(description = "true = só ativos; false = só inativos")
            @RequestParam(required = false) Boolean ativo,
            @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return service.listar(nome, ativo, pageable);
    }

    @Operation(summary = "Busca um motorista pelo id")
    @ApiResponse(responseCode = "200", description = "Motorista encontrado")
    @ApiResponse(responseCode = "400", description = "Id inválido (não numérico)")
    @ApiResponse(responseCode = "304", description = "Não modificado: If-None-Match igual ao ETag atual (sem corpo)")
    @ApiResponse(responseCode = "404", description = "Motorista não existe")
    @Parameter(in = ParameterIn.HEADER, name = "If-None-Match", required = false,
            description = "ETag recebido na leitura anterior (com as aspas). Se o dado não mudou, a resposta é 304 sem corpo.")
    @GetMapping("/{id}")
    public MotoristaResponseDto detalhar(
            @Parameter(description = "Id do motorista") @PathVariable Long id) {
        return service.buscar(id);
    }

    @Operation(summary = "Cadastra um motorista",
            description = "Cria um novo motorista. O id é gerado automaticamente pelo banco: não informe o id no corpo.")
    @ApiResponse(responseCode = "201", description = "Motorista criado")
    @ApiResponse(responseCode = "400", description = "Campos obrigatórios ausentes ou em formato inválido")
    @ApiResponse(responseCode = "409", description = "CPF ou CNH já cadastrados")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MotoristaResponseDto criar(@RequestBody @Valid MotoristaRequestDto dto) {
        return service.criar(dto);
    }

    @Operation(summary = "Atualiza um motorista existente",
            description = "Substitui os dados do motorista indicado pelo id da URL. O motorista precisa existir; para cadastrar um novo, use POST. O campo 'ativo' só é alterado se for informado.")
    @ApiResponse(responseCode = "200", description = "Motorista atualizado")
    @ApiResponse(responseCode = "400", description = "Campos ausentes ou em formato inválido")
    @ApiResponse(responseCode = "404", description = "Motorista não existe")
    @ApiResponse(responseCode = "409", description = "CPF ou CNH já pertencem a outro motorista")
    @PutMapping("/{id}")
    public MotoristaResponseDto atualizar(
            @Parameter(description = "Id do motorista a atualizar") @PathVariable Long id,
            @RequestBody @Valid MotoristaRequestDto dto) {
        return service.atualizar(id, dto);
    }

    @Operation(summary = "Exclui um motorista")
    @ApiResponse(responseCode = "204", description = "Motorista excluído")
    @ApiResponse(responseCode = "404", description = "Motorista não existe")
    @ApiResponse(responseCode = "409", description = "Motorista possui viagens e não pode ser excluído")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@Parameter(description = "Id do motorista") @PathVariable Long id) {
        service.remover(id);
    }
}
