package com.example.mvphemec.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "CHECKLIST_ITEM")
public class ChecklistItem extends RegistroComIdAtribuido {
    @Id
    @Column(name = "id_item")
    private Integer id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_teste", nullable = false, length = 20)
    private TipoTeste tipoTeste;

    @NotBlank
    @Column(name = "descricao_teste", nullable = false, length = 255)
    private String descricaoTeste;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_manutencao", nullable = false)
    private Manutencao manutencao;
}
