package com.example.mvphemec.service;

import com.example.mvphemec.model.ChecklistItem;
import com.example.mvphemec.model.Manutencao;
import com.example.mvphemec.model.TipoTeste;
import com.example.mvphemec.model.TipoManutencao;
import com.example.mvphemec.repository.ChecklistItemRepository;
import com.example.mvphemec.repository.ManutencaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ChecklistItemService {
    private final ChecklistItemRepository checklistRepository;
    private final ManutencaoRepository manutencaoRepository;

    public ChecklistItemService(ChecklistItemRepository checklistRepository,
                                ManutencaoRepository manutencaoRepository) {
        this.checklistRepository = checklistRepository;
        this.manutencaoRepository = manutencaoRepository;
    }

    public ChecklistItem criar(Integer id, Integer manutencaoId, TipoTeste tipo,
                               String descricao) {
        if (checklistRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ID de item de checklist já cadastrado");
        }
        Manutencao manutencao = buscarManutencaoPreventiva(manutencaoId, true);
        ChecklistItem item = new ChecklistItem();
        item.setId(id);
        item.setManutencao(manutencao);
        item.setTipoTeste(tipo);
        item.setDescricaoTeste(descricao);
        return checklistRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<ChecklistItem> listarPorManutencao(Integer manutencaoId) {
        buscarManutencaoPreventiva(manutencaoId, false);
        return checklistRepository.findByManutencaoId(manutencaoId);
    }

    @Transactional(readOnly = true)
    public ChecklistItem buscar(Integer id) {
        return checklistRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Item de checklist não encontrado"));
    }

    public ChecklistItem atualizar(Integer id, Integer manutencaoId,
                                   TipoTeste tipo, String descricao) {
        ChecklistItem item = buscar(id);
        item.setManutencao(buscarManutencaoPreventiva(manutencaoId, true));
        item.setTipoTeste(tipo);
        item.setDescricaoTeste(descricao);
        return checklistRepository.save(item);
    }

    public void excluir(Integer id) {
        checklistRepository.delete(buscar(id));
    }

    private Manutencao buscarManutencaoPreventiva(Integer id, boolean paraAlteracao) {
        var registro = paraAlteracao ? manutencaoRepository.buscarParaAlteracao(id) : manutencaoRepository.findById(id);
        Manutencao manutencao = registro.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Manutenção não encontrada"));
        if (manutencao.getTipo() != TipoManutencao.PREVENTIVA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Itens de checklist só podem ser associados a manutenções preventivas");
        }
        return manutencao;
    }
}
