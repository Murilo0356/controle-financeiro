package com.ifpr.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ifpr.backend.model.Carteira;
import com.ifpr.backend.model.Usuario;

import jakarta.persistence.LockModeType;

public interface CarteiraRepository extends JpaRepository<Carteira, Long> {

    @Query("select c from Carteira c where c.dono = :usuario "
            + "or exists (select 1 from CarteiraMembro m where m.carteira = c and m.usuario = :usuario) "
            + "order by c.id")
    List<Carteira> findAcessiveis(@Param("usuario") Usuario usuario);

    Optional<Carteira> findFirstByDonoOrderByIdAsc(Usuario dono);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Carteira c where c.id = :id")
    Optional<Carteira> findByIdParaAtualizar(@Param("id") Long id);
}
