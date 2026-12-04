package com.example.mvphemec.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "MANUTENCAO")
public class Manutencao extends RegistroComIdAtribuido {
    @Id
    @Column(name = "id_manutencao")
    private Integer id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_manutencao", nullable = false, length = 20)
    private TipoManutencao tipo;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_os", nullable = false)
    private OrdemServico ordemServico;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @NotNull
    @Column(name = "data_execucao", nullable = false)
    private LocalDateTime dataExecucao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_substituicao", length = 20)
    private StatusSubstituicao statusSubstituicao;

    @Enumerated(EnumType.STRING)
    @Column(name = "checklist_status", length = 20)
    private StatusChecklist checklistStatus;

    @Size(max = 500)
    @Column(name = "descricao_reparo", length = 500)
    private String descricaoReparo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_corretiva", length = 20)
    private StatusManutencaoCorretiva statusCorretiva;

    @Size(max = 500)
    @Column(name = "testes_finais", length = 500)
    private String testesFinais;

    @Embedded
    @Valid
    private AtendimentoTecnico atendimento;

    @AssertTrue(message = "Os campos informados não correspondem ao tipo de manutenção")
    public boolean isCamposCompativeisComTipo() {
        if (tipo == null) return true;
        boolean camposPreventiva = statusSubstituicao != null && checklistStatus != null;
        boolean dadosCorretiva = descricaoReparo != null || statusCorretiva != null || testesFinais != null;
        boolean camposCorretivaCompletos = descricaoReparo != null && !descricaoReparo.isBlank()
                && statusCorretiva != null && testesFinais != null && !testesFinais.isBlank();
        return switch (tipo) {
            case PREVENTIVA -> camposPreventiva && !dadosCorretiva;
            case CORRETIVA -> camposCorretivaCompletos && statusSubstituicao == null && checklistStatus == null;
            case PREDITIVA -> statusSubstituicao == null && checklistStatus == null
                    && descricaoReparo == null && statusCorretiva == null && testesFinais == null;
        };
    }
}
