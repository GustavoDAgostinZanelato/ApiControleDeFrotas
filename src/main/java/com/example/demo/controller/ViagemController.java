package com.example.demo.controller;

import java.time.LocalDate;

import com.example.demo.dto.ViagemRequestDto;
import com.example.demo.dto.ViagemResponseDto;
import com.example.demo.model.StatusViagem;
import com.example.demo.service.ViagemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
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
@RequestMapping("/viagens")
@Tag(name = "Viagens", description = "Execução de uma rota por um motorista com um veículo")
public class ViagemController {
    private final ViagemService service;

    public ViagemController(ViagemService service) {
        this.service = service;
    }

    @Operation(summary = "Lista viagens",
            description = "Lista paginada (page, size, sort), com filtros opcionais por status, rota, veículo, motorista e período da data de saída. Ordenação padrão: dataSaida.")
    @ApiResponse(responseCode = "200", description = "Página de viagens")
    @ApiResponse(responseCode = "400", description = "Parâmetro inválido (ex.: status inexistente, data fora do formato AAAA-MM-DD ou sort por campo inexistente)")
    @GetMapping
    public Page<ViagemResponseDto> listar(
            @Parameter(description = "Situação da viagem")
            @RequestParam(required = false) StatusViagem status,
            @Parameter(description = "Id da rota")
            @RequestParam(required = false) Long rotaId,
            @Parameter(description = "Id do veículo")
            @RequestParam(required = false) Long veiculoId,
            @Parameter(description = "Id do motorista")
            @RequestParam(required = false) Long motoristaId,
            @Parameter(description = "Saída a partir desta data, inclusive (AAAA-MM-DD)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate saidaDe,
            @Parameter(description = "Saída até esta data, inclusive (AAAA-MM-DD)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate saidaAte,
            @PageableDefault(size = 10, sort = "dataSaida") Pageable pageable) {
        return service.listar(status, rotaId, veiculoId, motoristaId, saidaDe, saidaAte, pageable);
    }

    @Operation(summary = "Busca uma viagem pelo id")
    @ApiResponse(responseCode = "200", description = "Viagem encontrada")
    @ApiResponse(responseCode = "400", description = "Id inválido (não numérico)")
    @ApiResponse(responseCode = "404", description = "Viagem não existe")
    @GetMapping("/{id}")
    public ViagemResponseDto detalhar(
            @Parameter(description = "Id da viagem") @PathVariable Long id) {
        return service.buscar(id);
    }

    @Operation(summary = "Agenda uma viagem",
            description = "Cria uma nova viagem. O id da viagem é gerado automaticamente: não o informe no corpo. "
                    + "Informe os ids de uma rota, um veículo e um motorista que já existam (rotaId, veiculoId, motoristaId). "
                    + "Sem 'status', a viagem nasce AGENDADA.")
    @ApiResponse(responseCode = "201", description = "Viagem criada")
    @ApiResponse(responseCode = "400", description = "Campos obrigatórios ausentes ou em formato inválido")
    @ApiResponse(responseCode = "404", description = "Rota, veículo ou motorista informado não existe")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada: rota inativa, veículo em manutenção ou inativo, "
            + "carga acima da capacidade, motorista inativo ou com CNH vencida, ou datas inconsistentes")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ViagemResponseDto criar(@RequestBody @Valid ViagemRequestDto dto) {
        return service.criar(dto);
    }

    @Operation(summary = "Atualiza uma viagem existente",
            description = "Substitui os dados da viagem indicada pelo id da URL. A viagem precisa existir; para agendar uma nova, use POST. "
                    + "Use este endpoint também para mudar o status (ex.: EM_ANDAMENTO, CONCLUIDA com dataChegada, CANCELADA). "
                    + "O 'status' só é alterado se for informado.")
    @ApiResponse(responseCode = "200", description = "Viagem atualizada")
    @ApiResponse(responseCode = "400", description = "Campos ausentes ou em formato inválido")
    @ApiResponse(responseCode = "404", description = "Viagem, rota, veículo ou motorista não existe")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada (mesmas regras do cadastro)")
    @PutMapping("/{id}")
    public ViagemResponseDto atualizar(
            @Parameter(description = "Id da viagem a atualizar") @PathVariable Long id,
            @RequestBody @Valid ViagemRequestDto dto) {
        return service.atualizar(id, dto);
    }

    @Operation(summary = "Exclui uma viagem")
    @ApiResponse(responseCode = "204", description = "Viagem excluída")
    @ApiResponse(responseCode = "404", description = "Viagem não existe")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@Parameter(description = "Id da viagem") @PathVariable Long id) {
        service.remover(id);
    }
}
