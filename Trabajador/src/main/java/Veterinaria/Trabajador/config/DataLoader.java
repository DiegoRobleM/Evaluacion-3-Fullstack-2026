package Veterinaria.Trabajador.config;

import Veterinaria.Trabajador.Model.Trabajador;
import Veterinaria.Trabajador.Repository.TrabajadorRepository;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Agrega trabajadores de prueba generados con Faker, SUMANDOLOS a los 5 que
 * ya inserta Flyway en V1__init_trabajadores.sql. Es ADITIVO: conserva la
 * data original para no romper las referencias (id_trabajador) que usan
 * Consultas y Citas.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private static final long TOTAL_DESEADO = 10;
    private static final int RUT_BASE = 50_000_000;

    private static final List<String> CARGOS = List.of(
            "Veterinario", "Veterinario", "Tecnico Veterinario", "Recepcionista", "Groomer"
    );

    private final TrabajadorRepository trabajadorRepository;
    private final Faker faker = new Faker(new Locale("es"));

    public DataLoader(TrabajadorRepository trabajadorRepository) {
        this.trabajadorRepository = trabajadorRepository;
    }

    @Override
    public void run(String... args) {
        long actuales = trabajadorRepository.count();
        if (actuales >= TOTAL_DESEADO) {
            log.info("Ya existen {} trabajadores (>= {}), se omite la carga adicional con Faker", actuales, TOTAL_DESEADO);
            return;
        }

        long porGenerar = TOTAL_DESEADO - actuales;
        log.info("Generando {} trabajadores adicionales con Faker...", porGenerar);

        for (int i = 0; i < porGenerar; i++) {
            String cargo = CARGOS.get(i % CARGOS.size());
            Trabajador trabajador = new Trabajador();
            trabajador.setNombre(faker.name().fullName());
            trabajador.setRut((RUT_BASE + i * 211) + "-" + faker.number().numberBetween(0, 9));
            trabajador.setCargo(cargo);
            trabajador.setEspecialidad(cargo.equals("Veterinario") ? faker.medical().diseaseName() : null);
            trabajador.setTelefono("+569" + faker.number().numberBetween(10000000, 99999999));
            trabajador.setEmail(faker.internet().emailAddress());
            trabajador.setFechaContratacion(LocalDate.now().minusDays(faker.number().numberBetween(30, 1500)));
            trabajador.setActivo(true);
            trabajadorRepository.save(trabajador);
        }
        log.info("Total de trabajadores luego de la carga con Faker: {}", trabajadorRepository.count());
    }
}
