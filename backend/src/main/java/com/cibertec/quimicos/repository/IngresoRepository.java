package com.cibertec.quimicos.repository;

import com.cibertec.quimicos.model.Ingreso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface IngresoRepository extends JpaRepository<Ingreso, Integer> {

    @Query("select distinct i from Ingreso i join fetch i.usuario left join fetch i.detalles d left join fetch d.quimico order by i.fechaHora desc")
    List<Ingreso> listarConDetalles();

    @Query("select d.quimico.idQuimico, sum(d.kg) from IngresoDetalle d where d.ingreso.fechaHora >= :desde group by d.quimico.idQuimico")
    List<Object[]> sumarKgPorQuimico(@Param("desde") LocalDateTime desde);

    @Query("select count(d) from IngresoDetalle d where d.quimico.idQuimico = :idQuimico")
    long contarPorQuimico(@Param("idQuimico") Integer idQuimico);
}
