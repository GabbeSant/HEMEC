package com.example.mvphemec.controller;

import com.example.mvphemec.model.*;
import com.example.mvphemec.service.ManutencaoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/manutencoes")
public class ManutencaoController {
    private final ManutencaoService service;
    public ManutencaoController(ManutencaoService service) { this.service = service; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ManutencaoResponse criar(@Valid @RequestBody ManutencaoRequest request) {
        return response(service.criar(entity(request), request.ordemServicoId(), request.usuarioId()));
    }
    @GetMapping public List<ManutencaoResponse> listar() { return service.listar().stream().map(this::response).toList(); }
    @GetMapping("/{id}") public ManutencaoResponse buscar(@PathVariable @Positive Integer id) { return response(service.buscar(id)); }
    @PutMapping("/{id}") public ManutencaoResponse atualizar(@PathVariable @Positive Integer id, @Valid @RequestBody ManutencaoRequest request) {
        return response(service.atualizar(id, entity(request), request.ordemServicoId(), request.usuarioId()));
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable @Positive Integer id) { service.excluir(id); }

    private Manutencao entity(ManutencaoRequest r) {
        Manutencao m = new Manutencao();
        m.setId(r.id()); m.setTipo(r.tipo()); m.setDataExecucao(r.dataExecucao());
        m.setStatusSubstituicao(r.statusSubstituicao()); m.setChecklistStatus(r.checklistStatus());
        m.setDescricaoReparo(r.descricaoReparo()); m.setStatusCorretiva(r.statusCorretiva()); m.setTestesFinais(r.testesFinais());
        return m;
    }
    private ManutencaoResponse response(Manutencao m) {
        return new ManutencaoResponse(m.getId(), m.getTipo(), m.getOrdemServico().getId(), m.getUsuario().getId(), m.getDataExecucao(),
                m.getStatusSubstituicao(), m.getChecklistStatus(), m.getDescricaoReparo(), m.getStatusCorretiva(), m.getTestesFinais());
    }
    public record ManutencaoRequest(@NotNull @Positive Integer id, @NotNull TipoManutencao tipo,
            @NotNull @Positive Integer ordemServicoId, @NotNull @Positive Integer usuarioId,
            @NotNull LocalDateTime dataExecucao, StatusSubstituicao statusSubstituicao,
            StatusChecklist checklistStatus, @Size(max=500) String descricaoReparo,
            StatusManutencaoCorretiva statusCorretiva, @Size(max=500) String testesFinais) {}
    public record ManutencaoResponse(Integer id, TipoManutencao tipo, Integer ordemServicoId, Integer usuarioId,
            LocalDateTime dataExecucao, StatusSubstituicao statusSubstituicao, StatusChecklist checklistStatus,
            String descricaoReparo, StatusManutencaoCorretiva statusCorretiva, String testesFinais) {}
}
