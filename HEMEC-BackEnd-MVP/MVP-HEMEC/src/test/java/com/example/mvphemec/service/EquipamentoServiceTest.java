package com.example.mvphemec.service;

import com.example.mvphemec.model.Criticidade;
import com.example.mvphemec.model.Equipamento;
import com.example.mvphemec.model.StatusEquipamento;
import com.example.mvphemec.repository.EquipamentoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class EquipamentoServiceTest {

    @Test
    void cadastraListaEBuscaEquipamento() {
        EquipamentoRepository repository = mock(EquipamentoRepository.class);
        EquipamentoService service = new EquipamentoService(repository);
        Equipamento equipamento = equipamento(1, "PAT-001");
        when(repository.save(equipamento)).thenReturn(equipamento);
        when(repository.findAll()).thenReturn(java.util.List.of(equipamento));
        when(repository.findById(1)).thenReturn(java.util.Optional.of(equipamento));

        service.cadastrarEquipamento(equipamento);

        assertEquals(1, service.listarEquipamentos().size());
        assertSame(equipamento, service.buscarPorId(1).orElseThrow());
        assertTrue(service.buscarPorId(2).isEmpty());
    }

    @Test
    void rejeitaIdDuplicado() {
        EquipamentoRepository repository = mock(EquipamentoRepository.class);
        EquipamentoService service = new EquipamentoService(repository);
        when(repository.existsById(1)).thenReturn(true);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.cadastrarEquipamento(equipamento(1, "PAT-002")));

        assertEquals(409, erro.getStatusCode().value());
    }

    @Test
    void rejeitaNumeroPatrimonialDuplicado() {
        EquipamentoRepository repository = mock(EquipamentoRepository.class);
        EquipamentoService service = new EquipamentoService(repository);
        when(repository.existsByNumeroPatrimonial("PAT-001")).thenReturn(true);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.cadastrarEquipamento(equipamento(2, "PAT-001")));

        assertEquals(409, erro.getStatusCode().value());
    }

    private Equipamento equipamento(int id, String patrimonio) {
        Equipamento e = new Equipamento();
        e.setId(id);
        e.setNumeroPatrimonial(patrimonio);
        e.setModelo("Modelo de teste");
        e.setStatusAtual(StatusEquipamento.ATIVO);
        e.setCriticidade(Criticidade.ALTA);
        return e;
    }
}
