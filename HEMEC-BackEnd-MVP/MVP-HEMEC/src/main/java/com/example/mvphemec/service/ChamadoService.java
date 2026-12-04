package com.example.mvphemec.service;

import com.example.mvphemec.model.Chamado;
import com.example.mvphemec.model.Equipamento;
import com.example.mvphemec.model.StatusChamado;
import com.example.mvphemec.model.Usuario;
import com.example.mvphemec.repository.ChamadoRepository;
import com.example.mvphemec.repository.EquipamentoRepository;
import com.example.mvphemec.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ChamadoService {
    private final ChamadoRepository chamadoRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final UsuarioRepository usuarioRepository;

    public ChamadoService(ChamadoRepository chamadoRepository, EquipamentoRepository equipamentoRepository,
                          UsuarioRepository usuarioRepository) {
        this.chamadoRepository = chamadoRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Chamado abrirChamado(Integer id, String descricao, Integer equipamentoId, Integer abertoPor) {
        if (chamadoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ID de chamado já cadastrado");
        }
        Equipamento equipamento = equipamentoRepository.findById(equipamentoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipamento não encontrado"));
        Usuario usuario = usuarioRepository.findById(abertoPor).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        Chamado chamado = new Chamado();
        chamado.setId(id);
        chamado.setDescricaoProblema(descricao);
        chamado.setDataAbertura(LocalDateTime.now());
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setUsuario(usuario);
        chamado.setEquipamento(equipamento);
        if (equipamento.getSetor() != null) chamado.setSetorAbertura(equipamento.getSetor().getNome());
        return chamadoRepository.save(chamado);
    }

    @Transactional(readOnly = true)
    public List<Chamado> listarChamados() { return chamadoRepository.findAll(); }

    @Transactional(readOnly = true)
    public Chamado buscar(Integer id) {
        return chamadoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado"));
    }

    public Chamado alterarStatus(Integer id, StatusChamado status) {
        Chamado chamado = buscar(id);
        chamado.setStatus(status);
        return chamado;
    }
}
