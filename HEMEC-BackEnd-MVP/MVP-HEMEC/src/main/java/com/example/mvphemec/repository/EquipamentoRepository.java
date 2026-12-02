package com.example.mvphemec.repository;

import com.example.mvphemec.model.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Integer> {
    boolean existsByNumeroPatrimonial(String numeroPatrimonial);
    boolean existsByNumeroPatrimonialAndIdNot(String numeroPatrimonial, Integer id);
}
