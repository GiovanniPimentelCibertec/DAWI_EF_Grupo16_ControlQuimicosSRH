package com.cibertec.quimicos.service;

import com.cibertec.quimicos.dto.QuimicoRequest;
import com.cibertec.quimicos.dto.QuimicoResponse;
import com.cibertec.quimicos.exception.RecursoNoEncontradoException;
import com.cibertec.quimicos.exception.ReglaNegocioException;
import com.cibertec.quimicos.model.Quimico;
import com.cibertec.quimicos.repository.ConsumoRepository;
import com.cibertec.quimicos.repository.IngresoRepository;
import com.cibertec.quimicos.repository.QuimicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class QuimicoService {

    private final QuimicoRepository quimicoRepository;
    private final IngresoRepository ingresoRepository;
    private final ConsumoRepository consumoRepository;

    public QuimicoService(QuimicoRepository quimicoRepository,
                          IngresoRepository ingresoRepository,
                          ConsumoRepository consumoRepository) {
        this.quimicoRepository = quimicoRepository;
        this.ingresoRepository = ingresoRepository;
        this.consumoRepository = consumoRepository;
    }

    public List<QuimicoResponse> listar() {
        return quimicoRepository.findAllByOrderByNombreAsc().stream().map(QuimicoResponse::de).toList();
    }

    public QuimicoResponse obtener(Integer id) {
        return QuimicoResponse.de(buscar(id));
    }

    @Transactional
    public QuimicoResponse crear(QuimicoRequest request) {
        if (quimicoRepository.existsByCodigo(request.codigo().trim())) {
            throw new ReglaNegocioException("Ya existe un químico con el código " + request.codigo());
        }
        Quimico quimico = new Quimico();
        quimico.setStockKg(BigDecimal.ZERO);
        copiarDatos(request, quimico);
        return QuimicoResponse.de(quimicoRepository.save(quimico));
    }

    @Transactional
    public QuimicoResponse actualizar(Integer id, QuimicoRequest request) {
        Quimico quimico = buscar(id);
        if (quimicoRepository.existsByCodigoAndIdQuimicoNot(request.codigo().trim(), id)) {
            throw new ReglaNegocioException("Ya existe un químico con el código " + request.codigo());
        }
        copiarDatos(request, quimico);
        return QuimicoResponse.de(quimicoRepository.save(quimico));
    }

    @Transactional
    public void eliminar(Integer id) {
        Quimico quimico = buscar(id);
        if (ingresoRepository.contarPorQuimico(id) > 0 || consumoRepository.countByQuimicoIdQuimico(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar " + quimico.getNombre()
                    + " porque tiene ingresos o consumos registrados");
        }
        quimicoRepository.delete(quimico);
    }

    public Quimico buscar(Integer id) {
        return quimicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Químico no encontrado: " + id));
    }

    public Quimico buscarParaMoverStock(Integer id) {
        return quimicoRepository.buscarConBloqueo(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Químico no encontrado: " + id));
    }

    public void moverStock(Quimico quimico, BigDecimal kg) {
        BigDecimal nuevo = quimico.getStockKg().add(kg);
        if (nuevo.signum() < 0) {
            throw new ReglaNegocioException("Stock insuficiente de " + quimico.getNombre()
                    + ". Disponible: " + quimico.getStockKg().setScale(1, RoundingMode.HALF_UP).toPlainString() + " kg");
        }
        quimico.setStockKg(nuevo);
    }

    private void copiarDatos(QuimicoRequest request, Quimico quimico) {
        quimico.setCodigo(request.codigo().trim().toUpperCase());
        quimico.setNombre(request.nombre().trim());
        quimico.setMarca(request.marca().trim());
        quimico.setLitrosPorGalon(request.litrosPorGalon());
        quimico.setKgPorGalon(request.kgPorGalon());
        quimico.setStockMinimoKg(request.stockMinimoKg());
        quimico.setLeadTimeDias(request.leadTimeDias());
    }
}
