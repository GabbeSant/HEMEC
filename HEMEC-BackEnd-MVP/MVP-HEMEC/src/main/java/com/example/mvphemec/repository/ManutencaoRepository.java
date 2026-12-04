package com.example.mvphemec.repository;

import com.example.mvphemec.model.Manutencao;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ManutencaoRepository extends JpaRepository<Manutencao, Integer> {
    boolean existsByOrdemServicoId(Integer ordemServicoId);
    List<Manutencao> findByOrdemServicoId(Integer ordemServicoId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Manutencao m where m.id = :id")
    Optional<Manutencao> buscarParaAlteracao(@Param("id") Integer id);
}
