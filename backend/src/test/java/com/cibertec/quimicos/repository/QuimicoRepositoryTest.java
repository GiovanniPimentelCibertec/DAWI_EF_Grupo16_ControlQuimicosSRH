package com.cibertec.quimicos.repository;

import com.cibertec.quimicos.model.Quimico;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class QuimicoRepositoryTest {

    @Autowired
    private QuimicoRepository quimicoRepository;

    @Test
    void insertar() {
        Quimico guardado = quimicoRepository.saveAndFlush(nuevo("TST-01"));

        assertNotNull(guardado.getIdQuimico());
        assertTrue(quimicoRepository.existsByCodigo("TST-01"));
    }

    @Test
    void actualizar() {
        Quimico guardado = quimicoRepository.saveAndFlush(nuevo("TST-02"));

        guardado.setNombre("Suavizante modificado");
        guardado.setStockMinimoKg(new BigDecimal("15.00"));
        quimicoRepository.saveAndFlush(guardado);

        Quimico leido = quimicoRepository.findById(guardado.getIdQuimico()).orElseThrow();
        assertEquals("Suavizante modificado", leido.getNombre());
        assertEquals(0, new BigDecimal("15.00").compareTo(leido.getStockMinimoKg()));
    }

    @Test
    void eliminar() {
        Quimico guardado = quimicoRepository.saveAndFlush(nuevo("TST-03"));
        Integer id = guardado.getIdQuimico();

        quimicoRepository.delete(guardado);
        quimicoRepository.flush();

        assertFalse(quimicoRepository.findById(id).isPresent());
    }

    @Test
    void listar() {
        int antes = quimicoRepository.findAllByOrderByNombreAsc().size();
        quimicoRepository.saveAndFlush(nuevo("TST-04"));

        List<Quimico> lista = quimicoRepository.findAllByOrderByNombreAsc();

        assertEquals(antes + 1, lista.size());
        assertTrue(lista.stream().anyMatch(q -> q.getCodigo().equals("TST-04")));
    }

    private Quimico nuevo(String codigo) {
        Quimico quimico = new Quimico();
        quimico.setCodigo(codigo);
        quimico.setNombre("Suavizante de prueba");
        quimico.setMarca("Neodeter");
        quimico.setLitrosPorGalon(new BigDecimal("20.00"));
        quimico.setKgPorGalon(new BigDecimal("20.50"));
        quimico.setStockKg(BigDecimal.ZERO);
        quimico.setStockMinimoKg(new BigDecimal("10.00"));
        quimico.setLeadTimeDias(7);
        return quimico;
    }
}
