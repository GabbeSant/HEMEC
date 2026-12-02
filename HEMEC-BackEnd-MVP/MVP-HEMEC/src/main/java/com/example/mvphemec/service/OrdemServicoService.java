package com.example.mvphemec.service;

import com.example.mvphemec.model.Avaliacao;
import com.example.mvphemec.model.Chamado;
import com.example.mvphemec.model.OrdemServico;
import com.example.mvphemec.repository.AvaliacaoRepository;
import com.example.mvphemec.repository.ChamadoRepository;
import com.example.mvphemec.repository.ManutencaoRepository;
import com.example.mvphemec.repository.OrdemServicoItemRepository;
import com.example.mvphemec.repository.OrdemServicoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class OrdemServicoService {

    private final OrdemServicoRepository ordemServicoRepository;
    private final ChamadoRepository chamadoRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final OrdemServicoItemRepository itemRepository;
    private final ManutencaoRepository manutencaoRepository;

    public OrdemServicoService(
            OrdemServicoRepository ordemServicoRepository,
            ChamadoRepository chamadoRepository,
            AvaliacaoRepository avaliacaoRepository,
            OrdemServicoItemRepository itemRepository,
            ManutencaoRepository manutencaoRepository) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.chamadoRepository = chamadoRepository;
        this.avaliacaoRepository = avaliacaoRepository;
        this.itemRepository = itemRepository;
        this.manutencaoRepository = manutencaoRepository;
    }

    @Transactional(readOnly = true)
    public List<OrdemServico> listarOrdensServico() {
        return ordemServicoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public OrdemServico buscarPorId(Integer id) {
        return ordemServicoRepository.findById(id)
                .orElseThrow(() -> naoEncontrada(id));
    }

    public OrdemServico criar(OrdemServico ordemServico) {
        if (ordemServicoRepository.existsById(ordemServico.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ID de ordem de serviço já cadastrado");
        }
        validarRelacionamentos(ordemServico);
        return ordemServicoRepository.save(ordemServico);
    }

    public OrdemServico atualizar(Integer id, OrdemServico dados) {
        OrdemServico existente = buscarPorId(id);
        validarRelacionamentos(dados);
        existente.setDataGeracao(dados.getDataGeracao());
        existente.setStatus(dados.getStatus());
        existente.setChamado(dados.getChamado());
        existente.setAvaliacao(dados.getAvaliacao());
        return ordemServicoRepository.save(existente);
    }

    public OrdemServico atualizarParcial(Integer id, OrdemServico dados) {
        OrdemServico existente = buscarPorId(id);
        if (dados.getDataGeracao() != null) existente.setDataGeracao(dados.getDataGeracao());
        if (dados.getStatus() != null) existente.setStatus(dados.getStatus());
        if (dados.getChamado() != null) existente.setChamado(carregarChamado(dados.getChamado().getId()));
        if (dados.getAvaliacao() != null) existente.setAvaliacao(carregarAvaliacao(dados.getAvaliacao().getId()));
        validarRelacionamentos(existente);
        return ordemServicoRepository.save(existente);
    }

    public void excluir(Integer id) {
        OrdemServico ordemServico = buscarPorId(id);
        if (possuiHistorico(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A ordem de serviço possui manutenção ou peças vinculadas e não pode ser excluída");
        }
        ordemServicoRepository.delete(ordemServico);
    }

    private void validarRelacionamentos(OrdemServico ordemServico) {
        Chamado chamado = carregarChamado(ordemServico.getChamado().getId());
        Avaliacao avaliacao = carregarAvaliacao(ordemServico.getAvaliacao().getId());
        if (!avaliacao.getChamado().getId().equals(chamado.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A avaliação informada não pertence ao chamado informado");
        }
        ordemServico.setChamado(chamado);
        ordemServico.setAvaliacao(avaliacao);
    }

    private Chamado carregarChamado(Integer id) {
        return chamadoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado: " + id));
    }

    private Avaliacao carregarAvaliacao(Integer id) {
        return avaliacaoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Avaliação não encontrada: " + id));
    }

    private boolean possuiHistorico(Integer id) {
        return itemRepository.existsByOrdemServicoId(id)
                || manutencaoRepository.existsByOrdemServicoId(id);
    }

    private ResponseStatusException naoEncontrada(Integer id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordem de serviço não encontrada: " + id);
    }
}
