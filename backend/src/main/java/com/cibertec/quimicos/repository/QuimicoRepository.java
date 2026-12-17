package com.cibertec.quimicos.repository;

import com.cibertec.quimicos.model.Quimico;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuimicoRepository extends JpaRepository<Quimico, Integer> {

    List<Quimico> findAllByOrderByNombreAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from Quimico q where q.idQuimico = :id")
    Optional<Quimico> buscarConBloqueo(@Param("id") Integer id);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdQuimicoNot(String codigo, Integer idQuimico);
}
