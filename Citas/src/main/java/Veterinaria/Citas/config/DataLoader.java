package Veterinaria.Citas.config;

import Veterinaria.Citas.Model.Cita;
import Veterinaria.Citas.Model.EstadoCita;
import Veterinaria.Citas.Repository.CitaRepository;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Carga citas de prueba con Faker. Se inserta directamente vía repository
 * (sin pasar por el Service ni por las validaciones contra Mascota/Trabajador),
 * igual como ya lo hacian las migraciones Flyway de los microservicios
 * existentes con sus INSERT iniciales.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final CitaRepository citaRepository;
    private final Faker faker = new Faker(new Locale("es"));

    private static final String[] MOTIVOS = {
            "Control de vacunas", "Consulta general", "Desparasitacion",
            "Revision post operatoria", "Chequeo de rutina", "Control de peso"
    };

    public DataLoader(CitaRepository citaRepository) {
        this.citaRepository = citaRepository;
    }

    @Override
    public void run(String... args) {
        if (citaRepository.count() > 0) {
            log.info("La tabla citas ya tiene datos, se omite la carga con Faker");
            return;
        }

        log.info("Generando citas de prueba con Faker...");
        for (int i = 0; i < 10; i++) {
            Cita cita = new Cita();
            cita.setIdMascota((long) faker.number().numberBetween(1, 7));
            cita.setIdTrabajador((long) faker.number().numberBetween(1, 5));
            cita.setFechaHora(LocalDateTime.now().plusDays(faker.number().numberBetween(1, 30))
                    .withHour(faker.number().numberBetween(9, 18)).withMinute(0).withSecond(0).withNano(0));
            cita.setMotivo(MOTIVOS[faker.number().numberBetween(0, MOTIVOS.length)]);
            cita.setEstado(EstadoCita.PENDIENTE);
            citaRepository.save(cita);
        }
        log.info("Se generaron {} citas de prueba", citaRepository.count());
    }
}
