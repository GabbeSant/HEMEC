package com.example.mvphemec.controller;

import com.example.mvphemec.model.Avaliacao;
import com.example.mvphemec.service.AvaliacaoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/avaliacoes")
public class AvaliacaoController {
    private final AvaliacaoService service;

    public AvaliacaoController(AvaliacaoService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AvaliacaoResponse criar(@Valid @RequestBody NovaAvaliacao request) {
        return response(service.criar(request.id(), request.chamadoId(), request.nivelUrgencia()));
    }

    @GetMapping
    public List<AvaliacaoResponse> listar() { return service.listar().stream().map(this::response).toList(); }

    @GetMapping("/{id}")
    public AvaliacaoResponse buscar(@PathVariable @Positive Integer id) { return response(service.buscar(id)); }

    private AvaliacaoResponse response(Avaliacao a) {
        return new AvaliacaoResponse(a.getId(), a.getChamado().getId(), a.getNivelUrgencia());
    }

    public record NovaAvaliacao(@NotNull @Positive Integer id,
                                @NotNull @Positive Integer chamadoId,
                                @NotNull Boolean nivelUrgencia) {}
    public record AvaliacaoResponse(Integer id, Integer chamadoId, Boolean nivelUrgencia) {}
}
