package com.cibertec.quimicos.repository;

import com.cibertec.quimicos.model.Operario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OperarioRepository extends JpaRepository<Operario, Integer> {

    Optional<Operario> findByDni(String dni);

    boolean existsByDni(String dni);

    List<Operario> findAllByOrderByNombresAsc();
}
