package com.example.mvphemec.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "EQUIPAMENTO")
public class Equipamento extends RegistroComIdAtribuido {

    @Id
    @Column(name = "id_equipamento")
    private Integer id;

    @NotBlank(message = "Informe o número patrimonial")
    @Column(name = "num_patrimonio", nullable = false, unique = true, length = 50)
    private String numeroPatrimonial;

    @NotBlank(message = "Informe o modelo")
    @Column(name = "modelo", nullable = false, length = 100)
    private String modelo;

    @Column(length = 100)
    private String nome;

    @Column(name = "numero_serie", length = 100)
    private String numeroSerie;

    @NotNull(message = "Informe o status atual")
    @Enumerated(EnumType.STRING)
    @Column(name = "status_atual", nullable = false, length = 20)
    private StatusEquipamento statusAtual;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_setor")
    private Setor setor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo")
    private TipoEquipamento tipoEquipamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fabricante")
    private Fabricante fabricante;

    @NotNull(message = "Informe a criticidade")
    @Enumerated(EnumType.STRING)
    @Column(name = "criticidade", nullable = false, length = 20)
    private Criticidade criticidade;
}
