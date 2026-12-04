package com.example.mvphemec.repository;

import com.example.mvphemec.model.Equipamento;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Integer> {
    interface Referencia {
        Integer getId();
        String getNome();
    }

    @Query("select s.id as id, concat(s.unidade.nome, ' / ', s.nome) as nome from Setor s order by s.unidade.nome, s.nome")
    List<Referencia> setores();

    @Query("select f.id as id, f.nome as nome from Fabricante f order by f.nome")
    List<Referencia> fabricantes();

    @Query("select t.id as id, t.descricao as nome from TipoEquipamento t order by t.descricao")
    List<Referencia> tipos();

    @Override
    @EntityGraph(attributePaths = {"setor", "fabricante"})
    List<Equipamento> findAll();

    @Override
    @EntityGraph(attributePaths = {"setor", "fabricante"})
    Optional<Equipamento> findById(Integer id);

    boolean existsByNumeroPatrimonial(String numeroPatrimonial);
    boolean existsByNumeroPatrimonialAndIdNot(String numeroPatrimonial, Integer id);
}
