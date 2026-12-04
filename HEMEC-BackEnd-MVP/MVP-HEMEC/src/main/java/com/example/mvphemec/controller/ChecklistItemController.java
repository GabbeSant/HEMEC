package com.example.mvphemec.controller;

import com.example.mvphemec.model.ChecklistItem;
import com.example.mvphemec.model.TipoTeste;
import com.example.mvphemec.service.ChecklistItemService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/checklists/itens")
public class ChecklistItemController {
    private final ChecklistItemService service;

    public ChecklistItemController(ChecklistItemService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChecklistItemResponse criar(@Valid @RequestBody ItemRequest request) {
        return response(service.criar(request.id(), request.manutencaoId(), request.tipoTeste(), request.descricao()));
    }

    @GetMapping("/manutencao/{manutencaoId}")
    public List<ChecklistItemResponse> listarPorManutencao(@PathVariable @Positive Integer manutencaoId) {
        return service.listarPorManutencao(manutencaoId).stream().map(this::response).toList();
    }

    @GetMapping("/{id}")
    public ChecklistItemResponse buscar(@PathVariable @Positive Integer id) { return response(service.buscar(id)); }

    @PutMapping("/{id}")
    public ChecklistItemResponse atualizar(@PathVariable @Positive Integer id, @Valid @RequestBody AtualizacaoItemRequest request) {
        return response(service.atualizar(id, request.manutencaoId(), request.tipoTeste(), request.descricao()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable @Positive Integer id) { service.excluir(id); }

    private ChecklistItemResponse response(ChecklistItem item) {
        return new ChecklistItemResponse(item.getId(), item.getManutencao().getId(), item.getTipoTeste(), item.getDescricaoTeste());
    }

    public record ItemRequest(@NotNull @Positive Integer id, @NotNull @Positive Integer manutencaoId,
                              @NotNull TipoTeste tipoTeste, @NotBlank @Size(max = 255) String descricao) {}
    public record AtualizacaoItemRequest(@NotNull @Positive Integer manutencaoId,
                              @NotNull TipoTeste tipoTeste, @NotBlank @Size(max = 255) String descricao) {}
    public record ChecklistItemResponse(Integer id, Integer manutencaoId, TipoTeste tipoTeste, String descricao) {}
}
