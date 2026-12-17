package com.cibertec.quimicos.controller;

import com.cibertec.quimicos.dto.HistorialResponse;
import com.cibertec.quimicos.service.HistorialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Historial", description = "Cambios hechos a ingresos y consumos")
@RequestMapping("/api/historial")
public class HistorialController {

    private final HistorialService historialService;

    public HistorialController(HistorialService historialService) {
        this.historialService = historialService;
    }

    @GetMapping
    @Operation(summary = "Listar los cambios más recientes")
    public List<HistorialResponse> listar() {
        return historialService.listar();
    }
}
