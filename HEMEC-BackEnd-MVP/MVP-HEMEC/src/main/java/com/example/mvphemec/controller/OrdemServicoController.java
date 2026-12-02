package com.example.mvphemec.controller;

import com.example.mvphemec.model.Avaliacao;
import com.example.mvphemec.model.Chamado;
import com.example.mvphemec.model.OrdemServico;
import com.example.mvphemec.model.StatusOrdemServico;
import com.example.mvphemec.service.OrdemServicoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/ordens-servico")
public class OrdemServicoController {

    private final OrdemServicoService ordemServicoService;

    public OrdemServicoController(OrdemServicoService ordemServicoService) {
        this.ordemServicoService = ordemServicoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdemServicoResponse criar(@Valid @RequestBody OrdemServicoRequest request) {
        return resposta(ordemServicoService.criar(entidade(request)));
    }

    @GetMapping
    public List<OrdemServicoResponse> listar() {
        return ordemServicoService.listarOrdensServico().stream().map(this::resposta).toList();
    }

    @GetMapping("/{id}")
    public OrdemServicoResponse buscarPorId(@PathVariable @Positive Integer id) {
        return resposta(ordemServicoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public OrdemServicoResponse atualizar(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody AtualizacaoOrdemServicoRequest request) {
        return resposta(ordemServicoService.atualizar(id, entidade(request)));
    }

    @PatchMapping("/{id}")
    public OrdemServicoResponse atualizarParcial(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody AtualizacaoParcialRequest request) {
        return resposta(ordemServicoService.atualizarParcial(id, entidadeParcial(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable @Positive Integer id) {
        ordemServicoService.excluir(id);
    }

    private OrdemServico entidade(OrdemServicoRequest request) {
        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setId(request.id());
        return preencher(request.dataGeracao(), request.status(), request.chamadoId(), request.avaliacaoId(), ordemServico);
    }

    private OrdemServico entidade(AtualizacaoOrdemServicoRequest request) {
        OrdemServico ordemServico = new OrdemServico();
        return preencher(request.dataGeracao(), request.status(), request.chamadoId(), request.avaliacaoId(), ordemServico);
    }

    private OrdemServico preencher(LocalDateTime dataGeracao, StatusOrdemServico status,
                                     Integer chamadoId, Integer avaliacaoId, OrdemServico ordemServico) {
        ordemServico.setDataGeracao(dataGeracao);
        ordemServico.setStatus(status);
        ordemServico.setChamado(referenciaChamado(chamadoId));
        ordemServico.setAvaliacao(referenciaAvaliacao(avaliacaoId));
        return ordemServico;
    }

    private OrdemServico entidadeParcial(AtualizacaoParcialRequest request) {
        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setDataGeracao(request.dataGeracao());
        ordemServico.setStatus(request.status());
        if (request.chamadoId() != null) ordemServico.setChamado(referenciaChamado(request.chamadoId()));
        if (request.avaliacaoId() != null) ordemServico.setAvaliacao(referenciaAvaliacao(request.avaliacaoId()));
        return ordemServico;
    }

    private Chamado referenciaChamado(Integer id) {
        Chamado chamado = new Chamado();
        chamado.setId(id);
        return chamado;
    }

    private Avaliacao referenciaAvaliacao(Integer id) {
        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setId(id);
        return avaliacao;
    }

    private OrdemServicoResponse resposta(OrdemServico ordemServico) {
        return new OrdemServicoResponse(ordemServico.getId(), ordemServico.getDataGeracao(),
                ordemServico.getStatus(), ordemServico.getChamado().getId(), ordemServico.getAvaliacao().getId());
    }

    public record OrdemServicoRequest(
            @NotNull @Positive Integer id,
            @NotNull LocalDateTime dataGeracao,
            @NotNull StatusOrdemServico status,
            @NotNull @Positive Integer chamadoId,
            @NotNull @Positive Integer avaliacaoId) {}

    public record AtualizacaoOrdemServicoRequest(
            @NotNull LocalDateTime dataGeracao,
            @NotNull StatusOrdemServico status,
            @NotNull @Positive Integer chamadoId,
            @NotNull @Positive Integer avaliacaoId) {}

    public record AtualizacaoParcialRequest(
            LocalDateTime dataGeracao,
            StatusOrdemServico status,
            @Positive Integer chamadoId,
            @Positive Integer avaliacaoId) {}

    public record OrdemServicoResponse(
            Integer id,
            LocalDateTime dataGeracao,
            StatusOrdemServico status,
            Integer chamadoId,
            Integer avaliacaoId) {}
}
