package com.ifpr.backend.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.Categoria;
import com.ifpr.backend.model.Transacao;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    List<Transacao> findByCarteiraInOrderByDataDescIdDesc(Collection<Carteira> carteiras);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Transacao t set t.categoria = null where t.categoria = :categoria")
    int desvincularCategoria(@Param("categoria") Categoria categoria);
}
