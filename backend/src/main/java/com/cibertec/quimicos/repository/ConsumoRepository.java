package com.cibertec.quimicos.repository;

import com.cibertec.quimicos.model.Consumo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ConsumoRepository extends JpaRepository<Consumo, Integer> {

    @Query("select c from Consumo c join fetch c.quimico join fetch c.operario "
            + "where (:idQuimico is null or c.quimico.idQuimico = :idQuimico) "
            + "and (:dni is null or c.operario.dni = :dni) order by c.fechaHora desc")
    List<Consumo> buscar(@Param("idQuimico") Integer idQuimico, @Param("dni") String dni, Pageable pagina);

    @Query("select c.quimico.idQuimico, c.turno, sum(c.kg) from Consumo c where c.fechaHora >= :desde group by c.quimico.idQuimico, c.turno")
    List<Object[]> sumarKgPorQuimicoYTurno(@Param("desde") LocalDateTime desde);

    long countByQuimicoIdQuimico(Integer idQuimico);

    long countByOperarioIdOperario(Integer idOperario);
}
