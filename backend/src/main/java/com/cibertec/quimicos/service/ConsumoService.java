package com.cibertec.quimicos.service;

import com.cibertec.quimicos.dto.ConsumoCorreccionRequest;
import com.cibertec.quimicos.dto.ConsumoRequest;
import com.cibertec.quimicos.dto.ConsumoResponse;
import com.cibertec.quimicos.exception.RecursoNoEncontradoException;
import com.cibertec.quimicos.model.Consumo;
import com.cibertec.quimicos.model.Operario;
import com.cibertec.quimicos.model.Quimico;
import com.cibertec.quimicos.repository.ConsumoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ConsumoService {

    private static final int MAXIMO_FILAS = 200;

    private final ConsumoRepository consumoRepository;
    private final QuimicoService quimicoService;
    private final OperarioService operarioService;
    private final HistorialService historialService;

    public ConsumoService(ConsumoRepository consumoRepository,
                          QuimicoService quimicoService,
                          OperarioService operarioService,
                          HistorialService historialService) {
        this.consumoRepository = consumoRepository;
        this.quimicoService = quimicoService;
        this.operarioService = operarioService;
        this.historialService = historialService;
    }

    public List<ConsumoResponse> listar(Integer idQuimico, String dni, boolean ocultarDni) {
        String filtroDni = (dni == null || dni.isBlank()) ? null : dni.trim();
        return consumoRepository.buscar(idQuimico, filtroDni, PageRequest.of(0, MAXIMO_FILAS))
                .stream().map(ConsumoResponse::de)
                .map(consumo -> ocultarDni ? consumo.conDniOculto() : consumo).toList();
    }

    @Transactional
    public ConsumoResponse registrar(ConsumoRequest request) {
        Operario operario = operarioService.buscarActivoPorDni(request.dni());
        Quimico quimico = quimicoService.buscarParaMoverStock(request.idQuimico());
        quimicoService.moverStock(quimico, request.kg().negate());

        LocalDateTime ahora = LocalDateTime.now().withNano(0);
        Consumo consumo = new Consumo();
        consumo.setFechaHora(ahora);
        consumo.setTurno(turnoSegunHora(ahora.getHour()));
        consumo.setQuimico(quimico);
        consumo.setOperario(operario);
        consumo.setKg(request.kg());
        return ConsumoResponse.de(consumoRepository.save(consumo));
    }

    @Transactional
    public ConsumoResponse corregir(Integer id, ConsumoCorreccionRequest request, String username) {
        Consumo consumo = buscar(id);
        Quimico quimico = consumo.getQuimico();
        BigDecimal kgAntes = consumo.getKg();
        BigDecimal stockAntes = quimico.getStockKg();
        quimicoService.moverStock(quimico, kgAntes.subtract(request.kg()));
        consumo.setKg(request.kg());
        if (kgAntes.compareTo(request.kg()) != 0) {
            historialService.registrar(username, "CONSUMO", "EDITO", id, describir(consumo)
                    + ": de " + unDecimal(kgAntes) + " kg a " + unDecimal(request.kg()) + " kg. Stock: de " + unDecimal(stockAntes)
                    + " kg a " + unDecimal(quimico.getStockKg()) + " kg");
        }
        return ConsumoResponse.de(consumoRepository.save(consumo));
    }

    @Transactional
    public void eliminar(Integer id, String username) {
        Consumo consumo = buscar(id);
        Quimico quimico = consumo.getQuimico();
        BigDecimal stockAntes = quimico.getStockKg();
        quimicoService.moverStock(quimico, consumo.getKg());
        historialService.registrar(username, "CONSUMO", "ELIMINO", id, describir(consumo)
                + ": se eliminó el consumo de " + unDecimal(consumo.getKg()) + " kg. Stock: de "
                + unDecimal(stockAntes) + " kg a " + unDecimal(quimico.getStockKg()) + " kg");
        consumoRepository.delete(consumo);
    }

    private String unDecimal(BigDecimal valor) {
        return valor.setScale(1, RoundingMode.HALF_UP).toPlainString();
    }

    private String describir(Consumo consumo) {
        return consumo.getQuimico().getNombre() + ", operario " + consumo.getOperario().getNombres();
    }

    public static String turnoSegunHora(int hora) {
        if (hora >= 6 && hora < 14) {
            return "MANANA";
        }
        if (hora >= 14 && hora < 22) {
            return "TARDE";
        }
        return "NOCHE";
    }

    private Consumo buscar(Integer id) {
        return consumoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Consumo no encontrado: " + id));
    }
}
