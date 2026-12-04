package com.example.mvphemec.repository;

import com.example.mvphemec.model.OrdemServicoItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdemServicoItemRepository extends JpaRepository<OrdemServicoItem, Integer> {
    boolean existsByOrdemServicoId(Integer ordemServicoId);
}
