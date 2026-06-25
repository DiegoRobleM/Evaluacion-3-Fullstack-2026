package Veterinaria.Servicios.config;

import Veterinaria.Servicios.Model.Servicio;
import Veterinaria.Servicios.Repository.ServicioRepository;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Genera servicios de prueba con Faker al iniciar la aplicacion, solo si la
 * tabla esta vacia. Flyway ya crea el esquema (V1__init_servicios.sql); este
 * componente se encarga de poblarla con datos realistas usando la libreria
 * DataFaker en vez de dejar los valores fijos en el script SQL.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final ServicioRepository servicioRepository;
    private final Faker faker = new Faker(new java.util.Locale("es"));

    // Catalogo base de tratamientos reales de una veterinaria; Faker se usa
    // para generar el precio y la duracion de cada uno de forma realista.
    private static final List<String> NOMBRES_BASE = List.of(
            "Consulta General", "Vacunacion Antirrabica", "Desparasitacion Interna",
            "Cirugia Menor", "Bano y Peluqueria", "Radiografia Simple",
            "Control de Peso", "Limpieza Dental", "Esterilizacion", "Curacion de Heridas"
    );

    public DataLoader(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    @Override
    public void run(String... args) {
        if (servicioRepository.count() > 0) {
            log.info("La tabla servicios ya tiene datos, se omite la carga con Faker");
            return;
        }

        log.info("Generando servicios de prueba con Faker...");
        for (String nombre : NOMBRES_BASE) {
            Servicio servicio = new Servicio();
            servicio.setNombre(nombre);
            servicio.setDescripcion(faker.text().text(40, 120).replace("\n", " "));
            servicio.setPrecio(BigDecimal.valueOf(faker.number().numberBetween(5000, 80000)));
            servicio.setDuracionMinutos(faker.number().numberBetween(15, 120));
            servicio.setActivo(true);
            servicioRepository.save(servicio);
        }
        log.info("Se generaron {} servicios de prueba", servicioRepository.count());
    }
}
