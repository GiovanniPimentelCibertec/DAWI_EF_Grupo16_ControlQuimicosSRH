package com.cibertec.quimicos.service;

import com.cibertec.quimicos.dto.IngresoRequest;
import com.cibertec.quimicos.dto.IngresoResponse;
import com.cibertec.quimicos.exception.RecursoNoEncontradoException;
import com.cibertec.quimicos.exception.ReglaNegocioException;
import com.cibertec.quimicos.model.Ingreso;
import com.cibertec.quimicos.model.IngresoDetalle;
import com.cibertec.quimicos.model.Quimico;
import com.cibertec.quimicos.repository.IngresoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class IngresoService {

    private final IngresoRepository ingresoRepository;
    private final QuimicoService quimicoService;
    private final UsuarioService usuarioService;
    private final HistorialService historialService;

    public IngresoService(IngresoRepository ingresoRepository,
                          QuimicoService quimicoService,
                          UsuarioService usuarioService,
                          HistorialService historialService) {
        this.ingresoRepository = ingresoRepository;
        this.quimicoService = quimicoService;
        this.usuarioService = usuarioService;
        this.historialService = historialService;
    }

    public List<IngresoResponse> listar() {
        return ingresoRepository.listarConDetalles().stream().map(IngresoResponse::de).toList();
    }

    public IngresoResponse obtener(Integer id) {
        return IngresoResponse.de(buscar(id));
    }

    @Transactional
    public IngresoResponse crear(IngresoRequest request, String username) {
        Ingreso ingreso = new Ingreso();
        ingreso.setFechaHora(LocalDateTime.now().withNano(0));
        ingreso.setUsuario(usuarioService.buscarPorUsername(username));
        ingreso.setNumeroGuia(request.numeroGuia().trim());
        ingreso.setObservacion(request.observacion());
        agregarDetalles(ingreso, request, Map.of());
        return IngresoResponse.de(ingresoRepository.save(ingreso));
    }

    @Transactional
    public IngresoResponse actualizar(Integer id, IngresoRequest request, String username) {
        Ingreso ingreso = buscar(id);
        String antes = describir(ingreso);
        Set<Quimico> afectados = new HashSet<>();
        Map<Integer, IngresoDetalle> anteriores = new HashMap<>();
        for (IngresoDetalle detalle : ingreso.getDetalles()) {
            Quimico quimico = quimicoService.buscarParaMoverStock(detalle.getQuimico().getIdQuimico());
            quimico.setStockKg(quimico.getStockKg().subtract(detalle.getKg()));
            afectados.add(quimico);
            anteriores.put(quimico.getIdQuimico(), detalle);
        }
        ingreso.getDetalles().clear();
        ingreso.setNumeroGuia(request.numeroGuia().trim());
        ingreso.setObservacion(request.observacion());
        agregarDetalles(ingreso, request, anteriores);
        for (Quimico quimico : afectados) {
            if (quimico.getStockKg().signum() < 0) {
                throw new ReglaNegocioException("La corrección deja en negativo el stock de " + quimico.getNombre()
                        + " porque parte ya se consumió");
            }
        }
        historialService.registrar(username, "INGRESO", "EDITO", id,
                "Antes: " + antes + ". Ahora: " + describir(ingreso));
        return IngresoResponse.de(ingresoRepository.save(ingreso));
    }

    @Transactional
    public void eliminar(Integer id, String username) {
        Ingreso ingreso = buscar(id);
        for (IngresoDetalle detalle : ingreso.getDetalles()) {
            Quimico quimico = quimicoService.buscarParaMoverStock(detalle.getQuimico().getIdQuimico());
            if (quimico.getStockKg().compareTo(detalle.getKg()) < 0) {
                throw new ReglaNegocioException("No se puede eliminar el ingreso porque parte de "
                        + quimico.getNombre() + " ya se consumió");
            }
            quimicoService.moverStock(quimico, detalle.getKg().negate());
        }
        historialService.registrar(username, "INGRESO", "ELIMINO", id, "Se eliminó: " + describir(ingreso));
        ingresoRepository.delete(ingreso);
    }

    private String describir(Ingreso ingreso) {
        StringBuilder texto = new StringBuilder("guía " + ingreso.getNumeroGuia());
        for (IngresoDetalle detalle : ingreso.getDetalles()) {
            texto.append(", ").append(detalle.getQuimico().getNombre()).append(" ")
                    .append(detalle.getGalones()).append(" gal (").append(detalle.getKg().setScale(1, RoundingMode.HALF_UP).toPlainString()).append(" kg)");
        }
        return texto.toString();
    }

    private void agregarDetalles(Ingreso ingreso, IngresoRequest request, Map<Integer, IngresoDetalle> anteriores) {
        Set<Integer> usados = new HashSet<>();
        for (IngresoRequest.Detalle item : request.detalles()) {
            if (!usados.add(item.idQuimico())) {
                throw new ReglaNegocioException("Hay un químico repetido en el ingreso");
            }
            Quimico quimico = quimicoService.buscarParaMoverStock(item.idQuimico());
            IngresoDetalle anterior = anteriores.get(item.idQuimico());
            BigDecimal kg = anterior != null && anterior.getGalones().equals(item.galones())
                    ? anterior.getKg()
                    : quimico.getKgPorGalon().multiply(BigDecimal.valueOf(item.galones()));
            IngresoDetalle detalle = new IngresoDetalle();
            detalle.setIngreso(ingreso);
            detalle.setQuimico(quimico);
            detalle.setGalones(item.galones());
            detalle.setKg(kg);
            ingreso.getDetalles().add(detalle);
            quimico.setStockKg(quimico.getStockKg().add(kg));
        }
    }

    private Ingreso buscar(Integer id) {
        return ingresoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ingreso no encontrado: " + id));
    }
}
