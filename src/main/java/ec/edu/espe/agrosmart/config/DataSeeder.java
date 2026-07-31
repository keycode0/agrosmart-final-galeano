package ec.edu.espe.agrosmart.config;

import ec.edu.espe.agrosmart.entity.ProductoEntity;
import ec.edu.espe.agrosmart.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductoRepository repository;

    public DataSeeder(ProductoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            // 3 válidos: precio > 0 y con correos
            repository.save(new ProductoEntity("Banano organico Cavendish",
                    new BigDecimal("8.50"), 500, "Banano",
                    "ventas@agrosmart.ec,exportacion@agrosmart.ec"));
            repository.save(new ProductoEntity("Banano organico baby",
                    new BigDecimal("6.75"), 300, "Banano",
                    "pedidos@agrosmart.ec"));
            repository.save(new ProductoEntity("Banano organico premium exportacion",
                    new BigDecimal("9.20"), 250, "Banano",
                    "comercial@agrosmart.ec,logistica@agrosmart.ec"));

            // Inválido 1: precio = 0 (con correos)
            repository.save(new ProductoEntity("Banano organico rechazo calidad",
                    new BigDecimal("0.00"), 100, "Banano",
                    "ventas@agrosmart.ec"));

            // Inválido 2: sin correos (con precio > 0)
            repository.save(new ProductoEntity("Banano organico sin contacto",
                    new BigDecimal("5.00"), 150, "Banano",
                    ""));
        }
    }
}
