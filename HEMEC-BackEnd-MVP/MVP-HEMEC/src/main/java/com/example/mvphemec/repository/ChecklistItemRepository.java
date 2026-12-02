package com.example.mvphemec.repository;

import com.example.mvphemec.model.ChecklistItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChecklistItemRepository extends JpaRepository<ChecklistItem, Integer> {
    boolean existsByManutencaoId(Integer manutencaoId);
    java.util.List<ChecklistItem> findByManutencaoId(Integer manutencaoId);
}
