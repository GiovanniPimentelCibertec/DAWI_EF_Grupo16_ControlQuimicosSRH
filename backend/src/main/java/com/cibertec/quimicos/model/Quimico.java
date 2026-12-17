package com.cibertec.quimicos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "quimico")
@Getter
@Setter
public class Quimico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_quimico")
    private Integer idQuimico;

    @Column(name = "codigo", nullable = false, unique = true, length = 10)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 80)
    private String nombre;

    @Column(name = "marca", nullable = false, length = 50)
    private String marca;

    @Column(name = "litros_por_galon", nullable = false, precision = 8, scale = 2)
    private BigDecimal litrosPorGalon;

    @Column(name = "kg_por_galon", nullable = false, precision = 8, scale = 2)
    private BigDecimal kgPorGalon;

    @Column(name = "stock_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal stockKg = BigDecimal.ZERO;

    @Column(name = "stock_minimo_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal stockMinimoKg;

    @Column(name = "lead_time_dias", nullable = false)
    private Integer leadTimeDias = 7;
}
