package com.cibertec.quimicos.service;

import com.cibertec.quimicos.dto.OperarioRequest;
import com.cibertec.quimicos.dto.OperarioResponse;
import com.cibertec.quimicos.exception.RecursoNoEncontradoException;
import com.cibertec.quimicos.exception.ReglaNegocioException;
import com.cibertec.quimicos.model.Operario;
import com.cibertec.quimicos.repository.ConsumoRepository;
import com.cibertec.quimicos.repository.OperarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class OperarioService {

    private final OperarioRepository operarioRepository;
    private final ConsumoRepository consumoRepository;

    public OperarioService(OperarioRepository operarioRepository, ConsumoRepository consumoRepository) {
        this.operarioRepository = operarioRepository;
        this.consumoRepository = consumoRepository;
    }

    public List<OperarioResponse> listar() {
        return operarioRepository.findAllByOrderByNombresAsc().stream().map(OperarioResponse::de).toList();
    }

    public OperarioResponse obtenerPorDni(String dni) {
        return OperarioResponse.de(buscarActivoPorDni(dni));
    }

    @Transactional
    public OperarioResponse crear(OperarioRequest request) {
        if (operarioRepository.existsByDni(request.dni())) {
            throw new ReglaNegocioException("Ya existe un operario con el DNI " + request.dni());
        }
        Operario operario = new Operario();
        operario.setDni(request.dni());
        operario.setNombres(request.nombres().trim());
        operario.setActivo(request.activo());
        return OperarioResponse.de(operarioRepository.save(operario));
    }

    @Transactional
    public OperarioResponse actualizar(Integer id, OperarioRequest request) {
        Operario operario = buscar(id);
        if (!operario.getDni().equals(request.dni()) && operarioRepository.existsByDni(request.dni())) {
            throw new ReglaNegocioException("Ya existe un operario con el DNI " + request.dni());
        }
        operario.setDni(request.dni());
        operario.setNombres(request.nombres().trim());
        operario.setActivo(request.activo());
        return OperarioResponse.de(operarioRepository.save(operario));
    }

    @Transactional
    public void eliminar(Integer id) {
        Operario operario = buscar(id);
        if (consumoRepository.countByOperarioIdOperario(id) > 0) {
            throw new ReglaNegocioException("El operario tiene consumos registrados. Puede marcarlo como inactivo");
        }
        operarioRepository.delete(operario);
    }

    public Operario buscarActivoPorDni(String dni) {
        Operario operario = operarioRepository.findByDni(dni)
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay un operario con el DNI " + dni));
        if (!operario.isActivo()) {
            throw new ReglaNegocioException("El operario con DNI " + dni + " está inactivo");
        }
        return operario;
    }

    private Operario buscar(Integer id) {
        return operarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Operario no encontrado: " + id));
    }
}
