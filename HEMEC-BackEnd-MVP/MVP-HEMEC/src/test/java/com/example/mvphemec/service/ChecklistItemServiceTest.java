package com.example.mvphemec.service;

import com.example.mvphemec.model.*;
import com.example.mvphemec.repository.ChecklistItemRepository;
import com.example.mvphemec.repository.ManutencaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class ChecklistItemServiceTest {
    private ChecklistItemRepository itens;
    private ManutencaoRepository manutencoes;
    private ChecklistItemService service;

    @BeforeEach void setup() {
        itens = mock(ChecklistItemRepository.class);
        manutencoes = mock(ManutencaoRepository.class);
        service = new ChecklistItemService(itens, manutencoes);
        when(itens.save(any(ChecklistItem.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test void criaItemParaManutencaoPreventiva() {
        when(manutencoes.buscarParaAlteracao(5)).thenReturn(Optional.of(manutencao(5, TipoManutencao.PREVENTIVA)));
        ChecklistItem item = service.criar(1, 5, TipoTeste.VISUAL, "Inspecionar cabo");
        assertEquals(1, item.getId());
        assertEquals(TipoTeste.VISUAL, item.getTipoTeste());
        assertEquals(5, item.getManutencao().getId());
    }

    @Test void rejeitaChecklistEmManutencaoNaoPreventiva() {
        when(manutencoes.buscarParaAlteracao(6)).thenReturn(Optional.of(manutencao(6, TipoManutencao.CORRETIVA)));
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> service.criar(1, 6, TipoTeste.FUNCIONAL, "Testar alarmes")).getStatusCode());
        verify(itens, never()).save(any());
    }

    @Test void retorna404SeManutencaoNaoExiste() {
        when(manutencoes.buscarParaAlteracao(99)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.criar(1, 99, TipoTeste.VISUAL, "Inspeção")).getStatusCode());
    }

    private Manutencao manutencao(int id, TipoManutencao tipo) {
        Manutencao m = new Manutencao(); m.setId(id); m.setTipo(tipo); return m;
    }
}
