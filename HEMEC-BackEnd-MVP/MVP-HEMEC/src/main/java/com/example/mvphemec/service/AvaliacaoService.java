package com.example.mvphemec.service;

import com.example.mvphemec.model.Avaliacao;
import com.example.mvphemec.model.Chamado;
import com.example.mvphemec.repository.AvaliacaoRepository;
import com.example.mvphemec.repository.ChamadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class AvaliacaoService {
    private final AvaliacaoRepository repository;
    private final ChamadoRepository chamadoRepository;

    public AvaliacaoService(AvaliacaoRepository repository, ChamadoRepository chamadoRepository) {
        this.repository = repository;
        this.chamadoRepository = chamadoRepository;
    }

    public Avaliacao criar(Integer id, Integer chamadoId, Boolean nivelUrgencia) {
        if (repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ID de avaliação já cadastrado");
        }
        Chamado chamado = chamadoRepository.findById(chamadoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado"));
        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setId(id);
        avaliacao.setChamado(chamado);
        avaliacao.setNivelUrgencia(nivelUrgencia);
        return repository.save(avaliacao);
    }

    @Transactional(readOnly = true)
    public List<Avaliacao> listar() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Avaliacao buscar(Integer id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Avaliação não encontrada"));
    }
}
