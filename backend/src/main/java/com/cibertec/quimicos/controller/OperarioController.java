package com.cibertec.quimicos.controller;

import com.cibertec.quimicos.dto.OperarioRequest;
import com.cibertec.quimicos.dto.OperarioResponse;
import com.cibertec.quimicos.service.OperarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@Tag(name = "Operarios", description = "Lavanderos que descuentan con su DNI")
@RequestMapping("/api/operarios")
public class OperarioController {

    private final OperarioService operarioService;

    public OperarioController(OperarioService operarioService) {
        this.operarioService = operarioService;
    }

    @GetMapping
    @Operation(summary = "Listar operarios")
    public List<OperarioResponse> listar() {
        return operarioService.listar();
    }

    @GetMapping("/dni/{dni}")
    @Operation(summary = "Buscar un operario por DNI")
    public OperarioResponse obtenerPorDni(@PathVariable String dni) {
        return operarioService.obtenerPorDni(dni);
    }

    @PostMapping
    @Operation(summary = "Registrar un operario")
    public ResponseEntity<OperarioResponse> crear(@Valid @RequestBody OperarioRequest request) {
        OperarioResponse creado = operarioService.crear(request);
        return ResponseEntity.created(URI.create("/api/operarios/" + creado.idOperario())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un operario")
    public OperarioResponse actualizar(@PathVariable Integer id, @Valid @RequestBody OperarioRequest request) {
        return operarioService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un operario")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        operarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
