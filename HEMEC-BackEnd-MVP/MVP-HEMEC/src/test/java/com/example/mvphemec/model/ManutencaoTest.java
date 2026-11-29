package com.example.mvphemec.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ManutencaoTest {
    @Test
    void preventivaAceitaSeusCamposEspecificos() {
        Manutencao m = new Manutencao();
        m.setTipo(TipoManutencao.PREVENTIVA);
        m.setStatusSubstituicao(StatusSubstituicao.REALIZADA);
        m.setChecklistStatus(StatusChecklist.APROVADO);
        assertTrue(m.isCamposCompativeisComTipo());
    }

    @Test
    void corretivaExigeDescricaoStatusETestesSemCamposPreventivos() {
        Manutencao m = new Manutencao();
        m.setTipo(TipoManutencao.CORRETIVA);
        m.setDescricaoReparo("Reparo efetuado");
        m.setStatusCorretiva(StatusManutencaoCorretiva.CONCLUIDO);
        m.setTestesFinais("Teste aprovado");
        assertTrue(m.isCamposCompativeisComTipo());
        m.setChecklistStatus(StatusChecklist.APROVADO);
        assertFalse(m.isCamposCompativeisComTipo());
    }

    @Test
    void preditivaNaoAceitaCamposEspecificosDeOutrosTipos() {
        Manutencao m = new Manutencao();
        m.setTipo(TipoManutencao.PREDITIVA);
        assertTrue(m.isCamposCompativeisComTipo());
        m.setStatusSubstituicao(StatusSubstituicao.PARCIAL);
        assertFalse(m.isCamposCompativeisComTipo());
    }
}
