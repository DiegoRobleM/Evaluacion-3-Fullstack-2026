package Veterinaria.Inventario.config;

import Veterinaria.Inventario.Model.Producto;
import Veterinaria.Inventario.Repository.ProductoRepository;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * Carga productos de prueba con Faker al iniciar, solo si la tabla esta vacia.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final ProductoRepository productoRepository;
    private final Faker faker = new Faker(new Locale("es"));

    private static final List<String> CATEGORIAS = List.of("Alimentos", "Medicamentos", "Higiene", "Accesorios");

    public DataLoader(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public void run(String... args) {
        if (productoRepository.count() > 0) {
            log.info("La tabla productos ya tiene datos, se omite la carga con Faker");
            return;
        }

        log.info("Generando productos de prueba con Faker...");
        for (int i = 0; i < 12; i++) {
            Producto producto = new Producto();
            producto.setNombre(faker.commerce().productName() + " #" + (i + 1));
            producto.setCategoria(CATEGORIAS.get(faker.number().numberBetween(0, CATEGORIAS.size())));
            producto.setStockActual(faker.number().numberBetween(0, 100));
            producto.setStockMinimo(faker.number().numberBetween(5, 20));
            producto.setPrecioUnitario(BigDecimal.valueOf(faker.number().numberBetween(1000, 60000)));
            producto.setActivo(true);
            productoRepository.save(producto);
        }
        log.info("Se generaron {} productos de prueba", productoRepository.count());
    }
}
