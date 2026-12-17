package com.cibertec.quimicos.repository;

import com.cibertec.quimicos.model.Historial;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface HistorialRepository extends JpaRepository<Historial, Integer> {

    @Query("select h from Historial h join fetch h.usuario order by h.fechaHora desc, h.idHistorial desc")
    List<Historial> listarRecientes(Pageable pagina);
}
