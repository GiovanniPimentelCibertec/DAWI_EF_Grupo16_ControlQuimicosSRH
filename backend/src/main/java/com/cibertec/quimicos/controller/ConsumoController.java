package com.cibertec.quimicos.controller;

import com.cibertec.quimicos.dto.ConsumoCorreccionRequest;
import com.cibertec.quimicos.dto.ConsumoRequest;
import com.cibertec.quimicos.dto.ConsumoResponse;
import com.cibertec.quimicos.service.ConsumoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@Tag(name = "Consumos", description = "Consumos por turno en kilos")
@RequestMapping("/api/consumos")
public class ConsumoController {

    private final ConsumoService consumoService;

    public ConsumoController(ConsumoService consumoService) {
        this.consumoService = consumoService;
    }

    @GetMapping
    @Operation(summary = "Listar consumos, con filtro por químico o DNI")
    public List<ConsumoResponse> listar(@RequestParam(required = false) Integer idQuimico,
                                        @RequestParam(required = false) String dni,
                                        Authentication authentication) {
        boolean esOperativo = authentication.getAuthorities().stream()
                .anyMatch(permiso -> permiso.getAuthority().equals("ROLE_OPERATIVO"));
        return consumoService.listar(idQuimico, dni, esOperativo);
    }

    @PostMapping
    @Operation(summary = "Registrar un consumo y descontar del stock")
    public ResponseEntity<ConsumoResponse> registrar(@Valid @RequestBody ConsumoRequest request) {
        ConsumoResponse creado = consumoService.registrar(request);
        return ResponseEntity.created(URI.create("/api/consumos/" + creado.idConsumo())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Corregir un consumo y recalcular el stock")
    public ConsumoResponse corregir(@PathVariable Integer id, @Valid @RequestBody ConsumoCorreccionRequest request,
                                    Authentication autenticacion) {
        return consumoService.corregir(id, request, autenticacion.getName());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un consumo y devolver el stock")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id, Authentication autenticacion) {
        consumoService.eliminar(id, autenticacion.getName());
        return ResponseEntity.noContent().build();
    }
}
