package com.cibertec.quimicos.controller;

import com.cibertec.quimicos.dto.PanelQuimicoResponse;
import com.cibertec.quimicos.service.PanelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Panel", description = "Resumen del stock y del consumo")
@RequestMapping("/api/panel")
public class PanelController {

    private final PanelService panelService;

    public PanelController(PanelService panelService) {
        this.panelService = panelService;
    }

    @GetMapping
    @Operation(summary = "Resumen de los últimos 30 días por químico")
    public List<PanelQuimicoResponse> resumen() {
        return panelService.resumen();
    }
}
