package ec.edu.espe.agrosmart.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductoTest {

    @Test
    void getters_alConstruir_debenDevolverLosValoresRecibidos() {
        // Arrange
        List<String> correos = List.of("ventas@agrosmart.ec");
        Producto producto = new Producto(1L, "Banano organico Cavendish", "Banano",
                new BigDecimal("8.50"), correos);

        // Act & Assert
        assertEquals(1L, producto.getId());
        assertEquals("Banano organico Cavendish", producto.getNombre());
        assertEquals(new BigDecimal("8.50"), producto.getPrecioUsd());
    }

    @Test
    void constructor_alMutarLaListaOriginalDespues_noDebeAfectarAlProducto() {
        // Arrange
        List<String> correos = new ArrayList<>();
        correos.add("ventas@agrosmart.ec");
        Producto producto = new Producto(1L, "Banano organico Cavendish", "Banano",
                new BigDecimal("8.50"), correos);

        // Act
        correos.add("intruso@mail.com");

        // Assert
        assertEquals(1, producto.getCorreosNotificacion().size());
    }

    @Test
    void getCorreosNotificacion_debeSerDistintaInstanciaEInmodificable() {
        // Arrange
        List<String> correos = new ArrayList<>(List.of("ventas@agrosmart.ec"));
        Producto producto = new Producto(1L, "Banano organico Cavendish", "Banano",
                new BigDecimal("8.50"), correos);

        // Act
        List<String> resultado = producto.getCorreosNotificacion();

        // Assert
        assertNotSame(correos, resultado);
        assertThrows(UnsupportedOperationException.class, () -> resultado.add("otro@mail.com"));
    }
}
