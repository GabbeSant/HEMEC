package com.example.mvphemec.repository;

import com.example.mvphemec.model.Manutencao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManutencaoRepository extends JpaRepository<Manutencao, Integer> {
    boolean existsByOrdemServicoId(Integer ordemServicoId);
}
