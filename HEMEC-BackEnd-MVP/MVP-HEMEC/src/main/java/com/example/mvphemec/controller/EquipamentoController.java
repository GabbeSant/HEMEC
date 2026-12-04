
package com.example.mvphemec.controller;

import com.example.mvphemec.model.Equipamento;
import com.example.mvphemec.model.Fabricante;
import com.example.mvphemec.model.Criticidade;
import com.example.mvphemec.model.Setor;
import com.example.mvphemec.model.StatusEquipamento;
import com.example.mvphemec.model.TipoEquipamento;
import com.example.mvphemec.service.EquipamentoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/equipamentos")
public class EquipamentoController {

    private final EquipamentoService equipamentoService;

    public EquipamentoController(EquipamentoService equipamentoService) {
        this.equipamentoService = equipamentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipamentoResponse cadastrarEquipamento(@Valid @RequestBody NovoEquipamentoRequest request) {
        Equipamento equipamento = new Equipamento();
        equipamento.setId(request.id());
        equipamento.setNome(request.nome() == null ? null : request.nome().strip());
        equipamento.setNumeroSerie(request.numeroSerie() == null ? null : request.numeroSerie().strip());
        equipamento.setNumeroPatrimonial(request.numeroPatrimonial().strip());
        equipamento.setModelo(request.modelo().strip());
        equipamento.setStatusAtual(request.statusAtual());
        equipamento.setCriticidade(request.criticidade());

        if (request.setorId() != null) {
            Setor setor = new Setor();
            setor.setId(request.setorId());
            equipamento.setSetor(setor);
        }
        if (request.tipoId() != null) {
            TipoEquipamento tipo = new TipoEquipamento();
            tipo.setId(request.tipoId());
            equipamento.setTipoEquipamento(tipo);
        }
        if (request.fabricanteId() != null) {
            Fabricante fabricante = new Fabricante();
            fabricante.setId(request.fabricanteId());
            equipamento.setFabricante(fabricante);
        }
        equipamentoService.cadastrarEquipamento(equipamento);
        return buscarPorId(request.id());
    }

    @GetMapping
    public List<EquipamentoResponse> listarEquipamentos() {
        return equipamentoService.listarEquipamentos().stream().map(this::response).toList();
    }

    @GetMapping("/referencias")
    public EquipamentoService.Referencias referencias() {
        return equipamentoService.referencias();
    }

    @GetMapping("/{id}")
    public EquipamentoResponse buscarPorId(@PathVariable @Positive Integer id) {
        Equipamento equipamento = equipamentoService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipamento não encontrado"));
        return response(equipamento);
    }

    private EquipamentoResponse response(Equipamento equipamento) {
        return new EquipamentoResponse(
                equipamento.getId(), equipamento.getNumeroPatrimonial(), equipamento.getModelo(),
                equipamento.getStatusAtual(), idDo(equipamento.getSetor()), idDo(equipamento.getTipoEquipamento()),
                idDo(equipamento.getFabricante()), equipamento.getCriticidade(), equipamento.getNome(), equipamento.getNumeroSerie(),
                equipamento.getSetor() == null ? null : equipamento.getSetor().getNome(),
                equipamento.getFabricante() == null ? null : equipamento.getFabricante().getNome());
    }

    private Integer idDo(Setor setor) { return setor == null ? null : setor.getId(); }
    private Integer idDo(TipoEquipamento tipo) { return tipo == null ? null : tipo.getId(); }
    private Integer idDo(Fabricante fabricante) { return fabricante == null ? null : fabricante.getId(); }

    public record NovoEquipamentoRequest(
            @NotNull @Positive Integer id,
            @NotBlank @Size(max = 50) String numeroPatrimonial,
            @NotBlank @Size(max = 100) String modelo,
            @NotNull StatusEquipamento statusAtual,
            @Positive Integer setorId,
            @Positive Integer tipoId,
            @Positive Integer fabricanteId,
            @NotNull Criticidade criticidade,
            @Size(max = 100) String nome,
            @Size(max = 100) String numeroSerie) {}

    public record EquipamentoResponse(
            Integer id,
            String numeroPatrimonial,
            String modelo,
            StatusEquipamento statusAtual,
            Integer setorId,
            Integer tipoId,
            Integer fabricanteId,
            Criticidade criticidade, String nome, String numeroSerie, String setorNome, String fabricanteNome) {}
}
