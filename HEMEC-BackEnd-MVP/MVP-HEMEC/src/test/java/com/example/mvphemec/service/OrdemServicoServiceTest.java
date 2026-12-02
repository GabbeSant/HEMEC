package com.example.mvphemec.service;

import com.example.mvphemec.model.Avaliacao;
import com.example.mvphemec.model.Chamado;
import com.example.mvphemec.model.OrdemServico;
import com.example.mvphemec.model.StatusOrdemServico;
import com.example.mvphemec.repository.AvaliacaoRepository;
import com.example.mvphemec.repository.ChamadoRepository;
import com.example.mvphemec.repository.ManutencaoRepository;
import com.example.mvphemec.repository.OrdemServicoItemRepository;
import com.example.mvphemec.repository.OrdemServicoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrdemServicoServiceTest {
    private OrdemServicoRepository osRepository;
    private ChamadoRepository chamadoRepository;
    private AvaliacaoRepository avaliacaoRepository;
    private OrdemServicoItemRepository itemRepository;
    private ManutencaoRepository manutencaoRepository;
    private OrdemServicoService service;

    @BeforeEach
    void setUp() {
        osRepository = mock(OrdemServicoRepository.class);
        chamadoRepository = mock(ChamadoRepository.class);
        avaliacaoRepository = mock(AvaliacaoRepository.class);
        itemRepository = mock(OrdemServicoItemRepository.class);
        manutencaoRepository = mock(ManutencaoRepository.class);
        service = new OrdemServicoService(osRepository, chamadoRepository, avaliacaoRepository,
                itemRepository, manutencaoRepository);
        when(osRepository.save(any(OrdemServico.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void listaOrdens() {
        when(osRepository.findAll()).thenReturn(List.of(ordem(1, 10, 20)));

        assertEquals(1, service.listarOrdensServico().size());
    }

    @Test
    void buscaPorIdOuRetorna404() {
        when(osRepository.findById(1)).thenReturn(Optional.of(ordem(1, 10, 20)));
        when(osRepository.findById(2)).thenReturn(Optional.empty());

        assertEquals(1, service.buscarPorId(1).getId());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.buscarPorId(2)).getStatusCode());
    }

    @Test
    void criaOrdemComRelacoesValidas() {
        prepararRelacoes(10, 20);
        when(osRepository.save(any(OrdemServico.class))).thenAnswer(inv -> inv.getArgument(0));

        OrdemServico salva = service.criar(ordem(1, 10, 20));

        assertEquals(1, salva.getId());
        assertEquals(10, salva.getChamado().getId());
        verify(osRepository).save(any(OrdemServico.class));
    }

    @Test
    void rejeitaIdDuplicado() {
        when(osRepository.existsById(1)).thenReturn(true);

        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.criar(ordem(1, 10, 20))).getStatusCode());
        verify(osRepository, never()).save(any());
    }

    @Test
    void rejeitaChamadoOuAvaliacaoInexistente() {
        when(chamadoRepository.findById(10)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.criar(ordem(1, 10, 20))).getStatusCode());

        when(chamadoRepository.findById(10)).thenReturn(Optional.of(chamado(10)));
        when(avaliacaoRepository.findById(20)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.criar(ordem(1, 10, 20))).getStatusCode());
    }

    @Test
    void rejeitaAvaliacaoDeOutroChamado() {
        prepararRelacoes(99, 20);

        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> service.criar(ordem(1, 10, 20))).getStatusCode());
    }

    @Test
    void atualizaEAtualizaParcialmente() {
        prepararRelacoes(10, 20);
        when(osRepository.findById(1)).thenReturn(Optional.of(ordem(1, 10, 20)));
        OrdemServico atualizada = ordem(1, 10, 20);
        atualizada.setStatus(StatusOrdemServico.CONCLUIDA);
        OrdemServico resultado = service.atualizar(1, atualizada);
        assertEquals(StatusOrdemServico.CONCLUIDA, resultado.getStatus());

        OrdemServico parcial = new OrdemServico();
        parcial.setStatus(StatusOrdemServico.CANCELADA);
        service.atualizarParcial(1, parcial);
        verify(osRepository, times(2)).save(any(OrdemServico.class));
    }

    @Test
    void excluiOrdemSemHistorico() {
        when(osRepository.findById(1)).thenReturn(Optional.of(ordem(1, 10, 20)));

        service.excluir(1);

        verify(osRepository).delete(any(OrdemServico.class));
    }

    @Test
    void bloqueiaExclusaoComPecasOuManutencao() {
        when(osRepository.findById(1)).thenReturn(Optional.of(ordem(1, 10, 20)));
        when(itemRepository.existsByOrdemServicoId(1)).thenReturn(true);

        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.excluir(1)).getStatusCode());
        verify(osRepository, never()).delete(any());
    }

    private void prepararRelacoes(int chamadoDaAvaliacao, int avaliacaoId) {
        when(chamadoRepository.findById(10)).thenReturn(Optional.of(chamado(10)));
        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setId(avaliacaoId);
        avaliacao.setChamado(chamado(chamadoDaAvaliacao));
        when(avaliacaoRepository.findById(avaliacaoId)).thenReturn(Optional.of(avaliacao));
    }

    private Chamado chamado(int id) {
        Chamado chamado = new Chamado();
        chamado.setId(id);
        return chamado;
    }

    private OrdemServico ordem(int id, int chamadoId, int avaliacaoId) {
        OrdemServico os = new OrdemServico();
        os.setId(id);
        os.setDataGeracao(LocalDateTime.now());
        os.setStatus(StatusOrdemServico.PENDENTE);
        os.setChamado(chamado(chamadoId));
        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setId(avaliacaoId);
        avaliacao.setChamado(chamado(chamadoId));
        os.setAvaliacao(avaliacao);
        return os;
    }
}
