package ec.edu.espe.agrosmart.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoFiltersTest {

    @Test
    void isValid_conPrecioMayorACeroYConCorreos_debeSerVerdadero() {
        Producto producto = new Producto(1L, "Banano", "Banano",
                new BigDecimal("8.50"), List.of("ventas@agrosmart.ec"));
        assertTrue(ProductoFilters.IS_VALID.test(producto));
    }

    @Test
    void isValid_conPrecioCero_debeSerFalso() {
        Producto producto = new Producto(1L, "Banano", "Banano",
                BigDecimal.ZERO, List.of("ventas@agrosmart.ec"));
        assertFalse(ProductoFilters.IS_VALID.test(producto));
    }

    @Test
    void isValid_conListaDeCorreosVacia_debeSerFalso() {
        Producto producto = new Producto(1L, "Banano", "Banano",
                new BigDecimal("8.50"), Collections.emptyList());
        assertFalse(ProductoFilters.IS_VALID.test(producto));
    }
}
