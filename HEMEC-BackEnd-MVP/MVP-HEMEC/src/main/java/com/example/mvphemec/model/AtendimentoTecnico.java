package com.example.mvphemec.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Embeddable
public record AtendimentoTecnico(
        @NotBlank @Size(max = 100) @Column(length = 100) String tecnico,
        @NotBlank @Size(max = 100) @Column(name = "setor_atendimento", length = 100) String setor,
        @NotBlank @Size(max = 500) @Column(name = "servico_executado", length = 500) String servico,
        @NotNull @Positive @Column(name = "minutos_trabalhados") Integer minutos,
        @NotNull @Enumerated(EnumType.STRING) Classificacao classificacao,
        @Size(max = 100) @Column(length = 100) String empresa) {

    public enum Classificacao { COI, COE }

    @JsonIgnore
    @AssertTrue(message = "Informe a empresa apenas para atendimento externo (COE)")
    public boolean isEmpresaValida() {
        boolean preenchida = empresa != null && !empresa.isBlank();
        return classificacao == Classificacao.COE ? preenchida : !preenchida;
    }
}
