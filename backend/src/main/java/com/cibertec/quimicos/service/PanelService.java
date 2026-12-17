package com.cibertec.quimicos.service;

import com.cibertec.quimicos.dto.PanelQuimicoResponse;
import com.cibertec.quimicos.model.Quimico;
import com.cibertec.quimicos.repository.ConsumoRepository;
import com.cibertec.quimicos.repository.IngresoRepository;
import com.cibertec.quimicos.repository.QuimicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PanelService {

    private static final int DIAS = 30;

    private final QuimicoRepository quimicoRepository;
    private final IngresoRepository ingresoRepository;
    private final ConsumoRepository consumoRepository;

    public PanelService(QuimicoRepository quimicoRepository,
                        IngresoRepository ingresoRepository,
                        ConsumoRepository consumoRepository) {
        this.quimicoRepository = quimicoRepository;
        this.ingresoRepository = ingresoRepository;
        this.consumoRepository = consumoRepository;
    }

    public List<PanelQuimicoResponse> resumen() {
        LocalDateTime desde = LocalDate.now().minusDays(DIAS).atStartOfDay();

        Map<Integer, BigDecimal> ingresado = new HashMap<>();
        for (Object[] fila : ingresoRepository.sumarKgPorQuimico(desde)) {
            ingresado.put((Integer) fila[0], (BigDecimal) fila[1]);
        }

        Map<String, BigDecimal> porTurno = new HashMap<>();
        for (Object[] fila : consumoRepository.sumarKgPorQuimicoYTurno(desde)) {
            porTurno.put(fila[0] + "-" + fila[1], (BigDecimal) fila[2]);
        }

        return quimicoRepository.findAllByOrderByNombreAsc().stream()
                .map(q -> armar(q, ingresado, porTurno))
                .toList();
    }

    private PanelQuimicoResponse armar(Quimico q, Map<Integer, BigDecimal> ingresado, Map<String, BigDecimal> porTurno) {
        BigDecimal manana = porTurno.getOrDefault(q.getIdQuimico() + "-MANANA", BigDecimal.ZERO);
        BigDecimal tarde = porTurno.getOrDefault(q.getIdQuimico() + "-TARDE", BigDecimal.ZERO);
        BigDecimal noche = porTurno.getOrDefault(q.getIdQuimico() + "-NOCHE", BigDecimal.ZERO);
        BigDecimal consumido = manana.add(tarde).add(noche);

        BigDecimal consumoDiario = consumido.divide(BigDecimal.valueOf(DIAS), 2, RoundingMode.HALF_UP);
        BigDecimal puntoPedido = consumoDiario.multiply(BigDecimal.valueOf(q.getLeadTimeDias()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal diasCobertura = consumoDiario.signum() == 0
                ? null
                : q.getStockKg().divide(consumoDiario, 1, RoundingMode.HALF_UP);
        BigDecimal galones = q.getStockKg().divide(q.getKgPorGalon(), 1, RoundingMode.HALF_UP);

        String estado = "VERDE";
        if (q.getStockKg().compareTo(q.getStockMinimoKg()) <= 0) {
            estado = "ROJO";
        } else if (q.getStockKg().compareTo(puntoPedido) <= 0) {
            estado = "AMARILLO";
        }

        return new PanelQuimicoResponse(q.getIdQuimico(), q.getCodigo(), q.getNombre(), q.getStockKg(), galones,
                q.getStockMinimoKg(), q.getLeadTimeDias(), consumoDiario, puntoPedido, diasCobertura, estado,
                ingresado.getOrDefault(q.getIdQuimico(), BigDecimal.ZERO), consumido, manana, tarde, noche);
    }
}
