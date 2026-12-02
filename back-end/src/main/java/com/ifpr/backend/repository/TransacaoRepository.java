package com.ifpr.backend.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.Categoria;
import com.ifpr.backend.model.Transacao;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    List<Transacao> findByCarteiraInOrderByDataDescIdDesc(Collection<Carteira> carteiras);

    @Query("select t from Transacao t "
            + "join fetch t.carteira "
            + "join fetch t.criadoPor "
            + "left join fetch t.categoria "
            + "where t.carteira in :carteiras and t.data between :inicio and :fim "
            + "order by t.data asc, t.id asc")
    List<Transacao> buscarPorPeriodo(
            @Param("carteiras") Collection<Carteira> carteiras,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    @Query("select t.carteira.id from Transacao t where t.id = :id")
    Optional<Long> findCarteiraIdById(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Transacao t set t.categoria = null where t.categoria = :categoria")
    int desvincularCategoria(@Param("categoria") Categoria categoria);
}
