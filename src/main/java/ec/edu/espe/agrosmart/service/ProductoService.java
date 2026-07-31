package ec.edu.espe.agrosmart.service;

import ec.edu.espe.agrosmart.domain.Producto;
import ec.edu.espe.agrosmart.domain.ProductoFilters;
import ec.edu.espe.agrosmart.exception.ProductoNoEncontradoException;
import ec.edu.espe.agrosmart.mapper.ProductoMapper;
import ec.edu.espe.agrosmart.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.util.Collections;

@Service
public class ProductoService {

    private final ProductoRepository repository;

    private static final Producto PRODUCTO_GENERICO = new Producto(
            0L, "Sin productos comercializables", "Banano",
            BigDecimal.ZERO, Collections.emptyList());

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public Flux<Producto> obtenerProductosComercializables() {
        // Mono.fromCallable: Defer the blocking JDBC call to execute lazily only upon subscription
        return Mono.fromCallable(repository::findAll)
                // subscribeOn: Direct the execution to the bounded elastic scheduler, preventing Netty's Event Loop starvation
                .subscribeOn(Schedulers.boundedElastic())
                // flatMapMany: Convert the Mono-wrapped List into a Flux sequence of individual products
                .flatMapMany(Flux::fromIterable)
                // map: Map the database JPA entity to the domain model
                .map(ProductoMapper::toDominio)
                // map: Apply name upper-casing logic to the product domain model (immutable copy)
                .map(ProductoFilters.A_MAYUSCULAS)
                // filter: Discard non-comercializable products (price <= 0 or empty emails)
                .filter(ProductoFilters.IS_VALID)
                // doOnNext: Side-effect tracing without modifying the stream elements
                .doOnNext(ProductoFilters.LOG_PRODUCTO)
                // defaultIfEmpty: Fallback to a default generic product if the filtered stream is empty
                .defaultIfEmpty(PRODUCTO_GENERICO);
    }

    public Mono<Producto> buscarPorId(Long id) {
        // Mono.fromCallable: Wrap the blocking database query to execute lazily upon subscription
        return Mono.fromCallable(() -> repository.findById(id))
                // subscribeOn: Isolate the blocking search query execution on boundedElastic
                .subscribeOn(Schedulers.boundedElastic())
                // flatMap: Unwrap the Optional result of the findById call into a Mono publisher
                .flatMap(Mono::justOrEmpty)
                // map: Map the entity to the domain model
                .map(ProductoMapper::toDominio)
                // switchIfEmpty: Emit a Mono.error if the product is not found in the database
                .switchIfEmpty(Mono.error(new ProductoNoEncontradoException(id)));
    }
}
