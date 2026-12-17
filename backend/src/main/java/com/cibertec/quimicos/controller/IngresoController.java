package com.cibertec.quimicos.controller;

import com.cibertec.quimicos.dto.IngresoRequest;
import com.cibertec.quimicos.dto.IngresoResponse;
import com.cibertec.quimicos.service.IngresoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
@Tag(name = "Ingresos", description = "Ingresos por guía en galones")
@RequestMapping("/api/ingresos")
public class IngresoController {

    private final IngresoService ingresoService;

    public IngresoController(IngresoService ingresoService) {
        this.ingresoService = ingresoService;
    }

    @GetMapping
    @Operation(summary = "Listar ingresos")
    public List<IngresoResponse> listar() {
        return ingresoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un ingreso")
    public IngresoResponse obtener(@PathVariable Integer id) {
        return ingresoService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar un ingreso y sumar al stock")
    public ResponseEntity<IngresoResponse> crear(@Valid @RequestBody IngresoRequest request,
                                                 Authentication autenticacion) {
        IngresoResponse creado = ingresoService.crear(request, autenticacion.getName());
        return ResponseEntity.created(URI.create("/api/ingresos/" + creado.idIngreso())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Corregir un ingreso y recalcular el stock")
    public IngresoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody IngresoRequest request,
                                      Authentication autenticacion) {
        return ingresoService.actualizar(id, request, autenticacion.getName());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un ingreso y recalcular el stock")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id, Authentication autenticacion) {
        ingresoService.eliminar(id, autenticacion.getName());
        return ResponseEntity.noContent().build();
    }
}
