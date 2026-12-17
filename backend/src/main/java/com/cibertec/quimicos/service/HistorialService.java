package com.cibertec.quimicos.service;

import com.cibertec.quimicos.dto.HistorialResponse;
import com.cibertec.quimicos.model.Historial;
import com.cibertec.quimicos.repository.HistorialRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class HistorialService {

    private static final int MAXIMO_FILAS = 200;
    private static final int LARGO_DETALLE = 500;

    private final HistorialRepository historialRepository;
    private final UsuarioService usuarioService;

    public HistorialService(HistorialRepository historialRepository, UsuarioService usuarioService) {
        this.historialRepository = historialRepository;
        this.usuarioService = usuarioService;
    }

    public List<HistorialResponse> listar() {
        return historialRepository.listarRecientes(PageRequest.of(0, MAXIMO_FILAS))
                .stream().map(HistorialResponse::de).toList();
    }

    @Transactional
    public void registrar(String username, String modulo, String accion, Integer idRegistro, String detalle) {
        Historial historial = new Historial();
        historial.setFechaHora(LocalDateTime.now().withNano(0));
        historial.setUsuario(usuarioService.buscarPorUsername(username));
        historial.setModulo(modulo);
        historial.setAccion(accion);
        historial.setIdRegistro(idRegistro);
        historial.setDetalle(detalle.length() > LARGO_DETALLE ? detalle.substring(0, LARGO_DETALLE) : detalle);
        historialRepository.save(historial);
    }
}
