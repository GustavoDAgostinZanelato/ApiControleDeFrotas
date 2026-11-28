package com.example.demo.service;


import com.example.demo.dto.RotaRequestDto;
import com.example.demo.dto.RotaResponseDto;
import com.example.demo.exception.ConflitoException;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.mapper.RotaMapper;
import com.example.demo.model.Rota;
import com.example.demo.repository.RotaRepository;
import com.example.demo.repository.ViagemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RotaService {
    private static final String RECURSO = "Rota";

    private final RotaRepository repository;
    private final RotaMapper mapper;

    private final ViagemRepository viagemRepository;

    public RotaService(RotaRepository repository, RotaMapper mapper, ViagemRepository viagemRepository) {
        this.repository = repository;
        this.mapper = mapper;
        this.viagemRepository = viagemRepository;
    }

    @Transactional(readOnly = true)
    public Page<RotaResponseDto> listar(String origem, String destino, Boolean ativa, Pageable pageable) {
        // Cada filtro só entra na consulta se foi informado.
        Specification<Rota> filtros = (root, query, cb) -> cb.conjunction();
        if (origem != null && !origem.isBlank()) {
            filtros = filtros.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("origem")), "%" + origem.toLowerCase() + "%"));
        }
        if (destino != null && !destino.isBlank()) {
            filtros = filtros.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("destino")), "%" + destino.toLowerCase() + "%"));
        }
        if (ativa != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("ativa"), ativa));
        }
        return repository.findAll(filtros, pageable).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public RotaResponseDto buscar(Long id) {
        return mapper.toDto(buscarEntidade(id));
    }

    @Transactional
    public RotaResponseDto criar(RotaRequestDto dto) {
        validarUnicidade(dto, null);
        Rota rota = mapper.toEntity(dto);
        rota.setAtiva(dto.ativa() == null ? Boolean.TRUE : dto.ativa());
        return mapper.toDto(repository.save(rota));
    }

    @Transactional
    public RotaResponseDto atualizar(Long id, RotaRequestDto dto) {
        Rota rota = buscarEntidade(id);
        validarUnicidade(dto, id);
        mapper.atualizar(rota, dto);
        if (dto.ativa() != null) {
            rota.setAtiva(dto.ativa());
        }
        return mapper.toDto(repository.save(rota));
    }

    @Transactional
    public void remover(Long id) {
        Rota rota = buscarEntidade(id);
        if (viagemRepository.existsByRotaId(id)) {
            throw new ConflitoException("Não é possível excluir a rota " + rota.getOrigem() + " - "
                    + rota.getDestino() + ": ela possui viagens");
        }
        repository.delete(rota);
    }

    // Também usado pela Viagem para localizar a rota (404 se não existir).
    public Rota buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO, id));
    }

    // idAtual é o id da própria rota no PUT (para ela não conflitar consigo mesma).
    private void validarUnicidade(RotaRequestDto dto, Long idAtual) {
        String origem = dto.origem().trim();
        String destino = dto.destino().trim();
        repository.findByOrigemIgnoreCaseAndDestinoIgnoreCase(origem, destino).ifPresent(outra -> {
            if (!outra.getId().equals(idAtual)) {
                throw new ConflitoException("Já existe uma rota de " + origem + " para " + destino);
            }
        });
    }
}
