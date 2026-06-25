package Veterinaria.Consultas.config;

import Veterinaria.Consultas.Model.Consulta;
import Veterinaria.Consultas.Repository.ConsultaRepository;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

/**
 * Genera consultas adicionales con Faker al iniciar la aplicacion. Flyway ya
 * crea 6 consultas (id_mascota 1 a 6, id_trabajador 1, 2 y 5) en
 * V1__init_consultas.sql; este componente solo agrega registros nuevos hasta
 * llegar a TOTAL_DESEADO, sin tocar los datos ya evaluados en la Evaluacion
 * 2. Las consultas nuevas referencian id_mascota 1 a 6 e id_trabajador 1 a 5,
 * que existen siempre en sus respectivas bases de datos sin depender del
 * orden de arranque de los microservicios.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);
    private static final long TOTAL_DESEADO = 12;
    private static final List<String> ESTADOS = List.of("PENDIENTE", "EN_CURSO", "COMPLETADA", "CANCELADA");
    private static final List<String> MOTIVOS = List.of(
            "Control de rutina", "Vacunacion anual", "Revision por vomitos", "Chequeo post-operatorio",
            "Cojera en pata trasera", "Perdida de apetito", "Control de peso", "Revision de oido"
    );
    private static final List<Integer> MINUTOS = List.of(0, 15, 30, 45);

    private final ConsultaRepository consultaRepository;
    private final Faker faker = new Faker(new Locale("es"));

    public DataLoader(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }

    @Override
    public void run(String... args) {
        long actuales = consultaRepository.count();
        if (actuales >= TOTAL_DESEADO) {
            log.info("Ya existen {} consultas (>= {}), se omite la carga adicional con Faker", actuales, TOTAL_DESEADO);
            return;
        }
        long porGenerar = TOTAL_DESEADO - actuales;
        log.info("Generando {} consultas adicionales con Faker...", porGenerar);
        for (int i = 0; i < porGenerar; i++) {
            Consulta consulta = new Consulta();
            consulta.setIdMascota((long) (i % 6) + 1);
            consulta.setIdTrabajador((long) (i % 5) + 1);
            consulta.setFechaConsulta(LocalDate.now().minusDays(faker.number().numberBetween(0, 200)));
            consulta.setHoraConsulta(LocalTime.of(faker.number().numberBetween(9, 18), MINUTOS.get(i % MINUTOS.size())));
            consulta.setMotivo(MOTIVOS.get(i % MOTIVOS.size()));
            consulta.setDiagnostico(faker.text().text(20, 80).replace("\n", " "));
            consulta.setTratamiento(faker.text().text(20, 80).replace("\n", " "));
            consulta.setEstado(ESTADOS.get(i % ESTADOS.size()));
            consulta.setObservaciones(faker.text().text(10, 60).replace("\n", " "));
            consultaRepository.save(consulta);
        }
        log.info("Total de consultas luego de la carga con Faker: {}", consultaRepository.count());
    }
}
