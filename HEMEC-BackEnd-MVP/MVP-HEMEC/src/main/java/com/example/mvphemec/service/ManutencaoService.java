package com.example.mvphemec.service;

import com.example.mvphemec.model.Manutencao;

import com.example.mvphemec.repository.ChecklistItemRepository;
import com.example.mvphemec.repository.ManutencaoRepository;
import com.example.mvphemec.repository.OrdemServicoRepository;
import com.example.mvphemec.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ManutencaoService {
    private final ManutencaoRepository manutencoes;
    private final OrdemServicoRepository ordens;
    private final UsuarioRepository usuarios;
    private final ChecklistItemRepository checklists;

    public ManutencaoService(ManutencaoRepository manutencoes, OrdemServicoRepository ordens,
                             UsuarioRepository usuarios, ChecklistItemRepository checklists) {
        this.manutencoes = manutencoes;
        this.ordens = ordens;
        this.usuarios = usuarios;
        this.checklists = checklists;
    }

    public Manutencao criar(Manutencao m, Integer osId, Integer usuarioId) {
        if (manutencoes.existsById(m.getId())) throw new ResponseStatusException(HttpStatus.CONFLICT, "ID de manutenção já cadastrado");
        m.setOrdemServico(ordens.findById(osId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "OS não encontrada")));
        m.setUsuario(usuarios.findById(usuarioId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")));
        if (!m.isCamposCompativeisComTipo()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Campos incompatíveis com o tipo de manutenção");
        return manutencoes.save(m);
    }

    @Transactional(readOnly = true)
    public List<Manutencao> listar(Integer osId) {
        return osId == null ? manutencoes.findAll() : manutencoes.findByOrdemServicoId(osId);
    }
    @Transactional(readOnly = true) public Manutencao buscar(Integer id) { return manutencoes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Manutenção não encontrada")); }

    public Manutencao atualizar(Integer id, Manutencao dados, Integer osId, Integer usuarioId) {
        Manutencao existente = buscarParaAlteracao(id);
        if (dados.getTipo() != existente.getTipo() && checklists.existsByManutencaoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A manutenção possui itens de checklist");
        }
        dados.setOrdemServico(ordens.findById(osId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "OS não encontrada")));
        dados.setUsuario(usuarios.findById(usuarioId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")));
        if (!dados.isCamposCompativeisComTipo()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Campos incompatíveis com o tipo de manutenção");
        existente.setOrdemServico(dados.getOrdemServico());
        existente.setUsuario(dados.getUsuario());
        existente.setTipo(dados.getTipo());
        existente.setDataExecucao(dados.getDataExecucao());
        existente.setStatusSubstituicao(dados.getStatusSubstituicao());
        existente.setChecklistStatus(dados.getChecklistStatus());
        existente.setDescricaoReparo(dados.getDescricaoReparo());
        existente.setStatusCorretiva(dados.getStatusCorretiva());
        existente.setTestesFinais(dados.getTestesFinais());
        if (dados.getAtendimento() != null) existente.setAtendimento(dados.getAtendimento());
        return existente;
    }

    public void excluir(Integer id) {
        Manutencao m = buscarParaAlteracao(id);
        if (checklists.existsByManutencaoId(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Remova os itens de checklist antes da manutenção");
        manutencoes.delete(m);
    }
    private Manutencao buscarParaAlteracao(Integer id) {
        return manutencoes.buscarParaAlteracao(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Manutenção não encontrada"));
    }
}
