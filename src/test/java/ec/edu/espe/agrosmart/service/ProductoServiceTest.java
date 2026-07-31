package ec.edu.espe.agrosmart.service;

import ec.edu.espe.agrosmart.entity.ProductoEntity;
import ec.edu.espe.agrosmart.exception.ProductoNoEncontradoException;
import ec.edu.espe.agrosmart.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

class ProductoServiceTest {

    @Test
    void obtenerProductosComercializables_conTresValidosYDosInvalidos_debeEmitirSoloLosValidos() {
        // Arrange
        ProductoRepository repo = Mockito.mock(ProductoRepository.class);
        Mockito.when(repo.findAll()).thenReturn(datosDePrueba());
        ProductoService service = new ProductoService(repo);

        // Act
        var flujo = service.obtenerProductosComercializables();

        // Assert
        StepVerifier.create(flujo)
                .expectNextCount(3)
                .verifyComplete();
    }

    @Test
    void obtenerProductosComercializables_conTodosInvalidos_debeEmitirElGenerico() {
        // Arrange
        ProductoRepository repo = Mockito.mock(ProductoRepository.class);
        Mockito.when(repo.findAll()).thenReturn(List.of(
                new ProductoEntity("A", BigDecimal.ZERO, 10, "Banano", "a@b.com"),
                new ProductoEntity("B", new BigDecimal("5.00"), 10, "Banano", "")
        ));
        ProductoService service = new ProductoService(repo);

        // Act & Assert
        StepVerifier.create(service.obtenerProductosComercializables())
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void buscarPorId_conIdInexistente_debeTerminarEnError() {
        // Arrange
        ProductoRepository repo = Mockito.mock(ProductoRepository.class);
        Mockito.when(repo.findById(any())).thenReturn(Optional.empty());
        ProductoService service = new ProductoService(repo);

        // Act & Assert
        StepVerifier.create(service.buscarPorId(999L))
                .expectError(ProductoNoEncontradoException.class)
                .verify();
    }

    private List<ProductoEntity> datosDePrueba() {
        return List.of(
                new ProductoEntity("Banano A", new BigDecimal("8.50"), 100, "Banano", "a@agrosmart.ec"),
                new ProductoEntity("Banano B", new BigDecimal("6.75"), 100, "Banano", "b@agrosmart.ec"),
                new ProductoEntity("Banano C", new BigDecimal("9.20"), 100, "Banano", "c@agrosmart.ec"),
                new ProductoEntity("Banano D", BigDecimal.ZERO, 100, "Banano", "d@agrosmart.ec"),
                new ProductoEntity("Banano E", new BigDecimal("5.00"), 100, "Banano", "")
        );
    }
}
