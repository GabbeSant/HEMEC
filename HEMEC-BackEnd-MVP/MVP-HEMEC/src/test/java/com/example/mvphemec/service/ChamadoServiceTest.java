package com.example.mvphemec.service;

import com.example.mvphemec.model.*;
import com.example.mvphemec.repository.ChamadoRepository;
import com.example.mvphemec.repository.EquipamentoRepository;
import com.example.mvphemec.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChamadoServiceTest {
    private ChamadoRepository chamados;
    private EquipamentoRepository equipamentos;
    private UsuarioRepository usuarios;
    private ChamadoService service;
    private Equipamento equipamento;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        chamados = mock(ChamadoRepository.class);
        equipamentos = mock(EquipamentoRepository.class);
        usuarios = mock(UsuarioRepository.class);
        service = new ChamadoService(chamados, equipamentos, usuarios);
        equipamento = new Equipamento();
        equipamento.setId(1);
        equipamento.setNumeroPatrimonial("PAT-001");
        equipamento.setModelo("MX450");
        equipamento.setStatusAtual(StatusEquipamento.ATIVO);
        equipamento.setCriticidade(Criticidade.ALTA);
        usuario = new Usuario();
        usuario.setId(2);
        when(equipamentos.findById(1)).thenReturn(Optional.of(equipamento));
        when(usuarios.findById(2)).thenReturn(Optional.of(usuario));
        when(chamados.save(any(Chamado.class))).thenAnswer(inv -> inv.getArgument(0));
        when(chamados.findAll()).thenReturn(List.of());
    }

    @Test
    void abreChamadoComStatusAbertoEData() {
        Chamado chamado = service.abrirChamado(10, "Equipamento não liga", 1, 2);

        assertEquals(10, chamado.getId());
        assertEquals("Equipamento não liga", chamado.getDescricaoProblema());
        assertSame(equipamento, chamado.getEquipamento());
        assertSame(usuario, chamado.getUsuario());
        assertEquals(StatusChamado.ABERTO, chamado.getStatus());
        assertNotNull(chamado.getDataAbertura());
    }

    @Test
    void listaChamadosPersistidos() {
        when(chamados.findAll()).thenReturn(List.of(new Chamado()));
        assertEquals(1, service.listarChamados().size());
    }

    @Test
    void rejeitaEquipamentoInexistente() {
        when(equipamentos.findById(99)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.abrirChamado(10, "Problema", 99, 2)).getStatusCode());
    }

    @Test
    void rejeitaUsuarioInexistente() {
        when(usuarios.findById(99)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.abrirChamado(10, "Problema", 1, 99)).getStatusCode());
    }

    @Test
    void rejeitaIdDuplicado() {
        when(chamados.existsById(10)).thenReturn(true);
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.abrirChamado(10, "Problema", 1, 2)).getStatusCode());
        verify(chamados, never()).save(any());
    }
}
