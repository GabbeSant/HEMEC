package com.example.mvphemec.service;

import com.example.mvphemec.model.Manutencao;
import com.example.mvphemec.model.OrdemServico;
import com.example.mvphemec.model.Usuario;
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

    @Transactional(readOnly = true) public List<Manutencao> listar() { return manutencoes.findAll(); }
    @Transactional(readOnly = true) public Manutencao buscar(Integer id) { return manutencoes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Manutenção não encontrada")); }

    public Manutencao atualizar(Integer id, Manutencao dados, Integer osId, Integer usuarioId) {
        Manutencao existente = buscar(id);
        dados.setId(id);
        dados.setOrdemServico(ordens.findById(osId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "OS não encontrada")));
        dados.setUsuario(usuarios.findById(usuarioId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")));
        if (!dados.isCamposCompativeisComTipo()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Campos incompatíveis com o tipo de manutenção");
        return manutencoes.save(dados);
    }

    public void excluir(Integer id) {
        Manutencao m = buscar(id);
        if (checklists.existsByManutencaoId(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Remova os itens de checklist antes da manutenção");
        manutencoes.delete(m);
    }
}
