package Veterinaria.Cliente.config;

import Veterinaria.Cliente.Model.Cliente;
import Veterinaria.Cliente.Repository.ClienteRepository;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Agrega clientes de prueba generados con Faker, SUMANDOLOS a los 5 clientes
 * que ya inserta Flyway en V1__init_clientes.sql (datos de la Evaluacion 2).
 * Es ADITIVO: no borra ni reemplaza la data existente, solo la complementa,
 * para no romper las referencias (id_cliente) que usan Mascota, Citas, etc.
 *
 * El RUT se genera con un rango fijo y separado del usado en el script SQL
 * (12.345.678 - 98.765.432) para evitar choques con la restriccion UNIQUE.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    // Total deseado de clientes (5 del SQL + 5 generados con Faker)
    private static final long TOTAL_DESEADO = 10;
    private static final int RUT_BASE = 40_000_000;

    private final ClienteRepository clienteRepository;
    private final Faker faker = new Faker(new Locale("es"));

    public DataLoader(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public void run(String... args) {
        long actuales = clienteRepository.count();
        if (actuales >= TOTAL_DESEADO) {
            log.info("Ya existen {} clientes (>= {}), se omite la carga adicional con Faker", actuales, TOTAL_DESEADO);
            return;
        }

        long porGenerar = TOTAL_DESEADO - actuales;
        log.info("Generando {} clientes adicionales con Faker...", porGenerar);

        for (int i = 0; i < porGenerar; i++) {
            Cliente cliente = new Cliente();
            cliente.setNombre(faker.name().fullName());
            cliente.setRut((RUT_BASE + i * 137) + "-" + faker.number().numberBetween(0, 9));
            cliente.setTelefono("+569" + faker.number().numberBetween(10000000, 99999999));
            cliente.setEmail(faker.internet().emailAddress());
            cliente.setDireccion(faker.address().streetAddress() + ", " + faker.address().city());
            cliente.setFechaRegistro(LocalDate.now().minusDays(faker.number().numberBetween(1, 400)));
            clienteRepository.save(cliente);
        }
        log.info("Total de clientes luego de la carga con Faker: {}", clienteRepository.count());
    }
}
