package com.example.mvphemec.service;

import com.example.mvphemec.model.Equipamento;
import com.example.mvphemec.repository.EquipamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EquipamentoService {
    private final EquipamentoRepository repository;

    public EquipamentoService(EquipamentoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Referencias referencias() {
        return new Referencias(repository.setores(), repository.fabricantes(), repository.tipos());
    }

    public record Referencias(List<EquipamentoRepository.Referencia> setores,
                              List<EquipamentoRepository.Referencia> fabricantes,
                              List<EquipamentoRepository.Referencia> tipos) {}

    public Equipamento cadastrarEquipamento(Equipamento equipamento) {
        if (repository.existsById(equipamento.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ID de equipamento já cadastrado");
        }
        if (repository.existsByNumeroPatrimonial(equipamento.getNumeroPatrimonial())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Número patrimonial já cadastrado");
        }
        return repository.save(equipamento);
    }

    @Transactional(readOnly = true)
    public List<Equipamento> listarEquipamentos() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Optional<Equipamento> buscarPorId(Integer id) { return repository.findById(id); }
}
