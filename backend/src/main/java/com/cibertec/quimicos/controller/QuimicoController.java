package com.cibertec.quimicos.controller;

import com.cibertec.quimicos.dto.QuimicoRequest;
import com.cibertec.quimicos.dto.QuimicoResponse;
import com.cibertec.quimicos.service.QuimicoService;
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
@Tag(name = "Químicos", description = "Mantenimiento de químicos")
@RequestMapping("/api/quimicos")
public class QuimicoController {

    private final QuimicoService quimicoService;

    public QuimicoController(QuimicoService quimicoService) {
        this.quimicoService = quimicoService;
    }

    @GetMapping
    @Operation(summary = "Listar químicos")
    public List<QuimicoResponse> listar() {
        return quimicoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un químico")
    public QuimicoResponse obtener(@PathVariable Integer id) {
        return quimicoService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar un químico")
    public ResponseEntity<QuimicoResponse> crear(@Valid @RequestBody QuimicoRequest request) {
        QuimicoResponse creado = quimicoService.crear(request);
        return ResponseEntity.created(URI.create("/api/quimicos/" + creado.idQuimico())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un químico")
    public QuimicoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody QuimicoRequest request) {
        return quimicoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un químico sin movimientos")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        quimicoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
