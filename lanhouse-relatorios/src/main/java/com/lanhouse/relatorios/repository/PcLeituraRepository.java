package com.lanhouse.relatorios.repository;

import com.lanhouse.relatorios.model.PcLeitura;
import org.springframework.data.repository.Repository;

import java.util.List;

// Estende Repository (e não JpaRepository) para não expor save/delete.
public interface PcLeituraRepository extends Repository<PcLeitura, Long> {

    List<PcLeitura> findAllByOrderByNomeAsc();
}
