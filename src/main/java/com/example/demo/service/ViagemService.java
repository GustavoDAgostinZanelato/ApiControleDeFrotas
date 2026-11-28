package com.example.demo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.example.demo.dto.ViagemRequestDto;
import com.example.demo.dto.ViagemResponseDto;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.exception.RegraNegocioException;
import com.example.demo.mapper.ViagemMapper;
import com.example.demo.model.Motorista;
import com.example.demo.model.Rota;
import com.example.demo.model.StatusVeiculo;
import com.example.demo.model.StatusViagem;
import com.example.demo.model.Veiculo;
import com.example.demo.model.Viagem;
import com.example.demo.repository.ViagemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ViagemService {
    private static final String RECURSO = "Viagem";

    private final ViagemRepository repository;
    private final ViagemMapper mapper;
    private final RotaService rotaService;
    private final VeiculoService veiculoService;
    private final MotoristaService motoristaService;

    public ViagemService(ViagemRepository repository, ViagemMapper mapper, RotaService rotaService,
                         VeiculoService veiculoService, MotoristaService motoristaService) {
        this.repository = repository;
        this.mapper = mapper;
        this.rotaService = rotaService;
        this.veiculoService = veiculoService;
        this.motoristaService = motoristaService;
    }

    @Transactional(readOnly = true)
    public Page<ViagemResponseDto> listar(StatusViagem status, Long rotaId, Long veiculoId, Long motoristaId,
                                          LocalDate saidaDe, LocalDate saidaAte, Pageable pageable) {
        // Cada filtro só entra na consulta se foi informado.
        Specification<Viagem> filtros = (root, query, cb) -> cb.conjunction();
        if (status != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (rotaId != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("rota").get("id"), rotaId));
        }
        if (veiculoId != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("veiculo").get("id"), veiculoId));
        }
        if (motoristaId != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("motorista").get("id"), motoristaId));
        }
        // Período pela data de saída: de 00:00 do primeiro dia até o fim do último dia.
        if (saidaDe != null) {
            LocalDateTime inicio = saidaDe.atStartOfDay();
            filtros = filtros.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.<LocalDateTime>get("dataSaida"), inicio));
        }
        if (saidaAte != null) {
            LocalDateTime fim = saidaAte.plusDays(1).atStartOfDay();
            filtros = filtros.and((root, query, cb) ->
                    cb.lessThan(root.<LocalDateTime>get("dataSaida"), fim));
        }
        return repository.findAll(filtros, pageable).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public ViagemResponseDto buscar(Long id) {
        return mapper.toDto(buscarEntidade(id));
    }

    @Transactional
    public ViagemResponseDto criar(ViagemRequestDto dto) {
        Viagem viagem = mapper.toEntity(dto);
        preencherRelacionamentos(viagem, dto);
        viagem.setStatus(dto.status() == null ? StatusViagem.AGENDADA : dto.status());
        validarRegras(viagem);
        return mapper.toDto(repository.save(viagem));
    }

    @Transactional
    public ViagemResponseDto atualizar(Long id, ViagemRequestDto dto) {
        Viagem viagem = buscarEntidade(id);
        mapper.atualizar(viagem, dto);
        preencherRelacionamentos(viagem, dto);
        if (dto.status() != null) {
            viagem.setStatus(dto.status());
        }
        validarRegras(viagem);
        return mapper.toDto(repository.save(viagem));
    }

    @Transactional
    public void remover(Long id) {
        repository.delete(buscarEntidade(id));
    }

    private Viagem buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO, id));
    }

    // Busca rota, veículo e motorista (404 se algum não existir).
    private void preencherRelacionamentos(Viagem viagem, ViagemRequestDto dto) {
        viagem.setRota(rotaService.buscarEntidade(dto.rotaId()));
        viagem.setVeiculo(veiculoService.buscarEntidade(dto.veiculoId()));
        viagem.setMotorista(motoristaService.buscarEntidade(dto.motoristaId()));
    }

    // Regras de negócio (422).
    private void validarRegras(Viagem viagem) {
        // As regras de datas valem sempre.
        if (viagem.getDataChegadaPrevista().isBefore(viagem.getDataSaida())) {
            throw new RegraNegocioException("A data de chegada prevista não pode ser anterior à data de saída");
        }
        if (viagem.getDataChegada() != null) {
            if (viagem.getStatus() != StatusViagem.CONCLUIDA) {
                throw new RegraNegocioException("A data de chegada só pode ser informada em viagem CONCLUIDA");
            }
            if (viagem.getDataChegada().isBefore(viagem.getDataSaida())) {
                throw new RegraNegocioException("A data de chegada não pode ser anterior à data de saída");
            }
        }

        // Viagem já encerrada é histórico: não revalida rota, veículo e motorista de hoje.
        if (viagem.getStatus() == StatusViagem.CONCLUIDA || viagem.getStatus() == StatusViagem.CANCELADA) {
            return;
        }

        Rota rota = viagem.getRota();
        if (!Boolean.TRUE.equals(rota.getAtiva())) {
            throw new RegraNegocioException("A rota " + rota.getOrigem() + " - " + rota.getDestino() + " está inativa");
        }

        Veiculo veiculo = viagem.getVeiculo();
        if (veiculo.getStatus() == StatusVeiculo.EM_MANUTENCAO || veiculo.getStatus() == StatusVeiculo.INATIVO) {
            throw new RegraNegocioException("O veículo " + veiculo.getPlaca() + " não está disponível ("
                    + veiculo.getStatus() + ")");
        }
        if (viagem.getCargaKg() > veiculo.getCapacidadeKg()) {
            throw new RegraNegocioException("A carga de " + viagem.getCargaKg() + " kg excede a capacidade do veículo ("
                    + veiculo.getCapacidadeKg() + " kg)");
        }

        Motorista motorista = viagem.getMotorista();
        if (!Boolean.TRUE.equals(motorista.getAtivo())) {
            throw new RegraNegocioException("O motorista " + motorista.getNome() + " está inativo");
        }
        if (motorista.getValidadeCnh().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("A CNH do motorista " + motorista.getNome() + " está vencida");
        }
    }
}
