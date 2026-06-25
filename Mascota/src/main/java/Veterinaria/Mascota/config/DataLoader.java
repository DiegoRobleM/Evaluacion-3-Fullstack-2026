package Veterinaria.Mascota.config;

import Veterinaria.Mascota.Model.Mascota;
import Veterinaria.Mascota.Repository.MascotaRepository;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Genera mascotas adicionales con Faker al iniciar la aplicacion. Flyway ya
 * crea 6 mascotas (id_cliente 1 a 5) en V1__init_mascotas.sql; este
 * componente solo agrega registros nuevos hasta llegar a TOTAL_DESEADO, sin
 * tocar los datos ya evaluados en la Evaluacion 2. Las mascotas nuevas se
 * asocian a los clientes con id 1 a 5, que existen siempre en la base de
 * datos de Cliente independientemente del orden de arranque de los servicios.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);
    private static final long TOTAL_DESEADO = 12;
    private static final List<String> ESPECIES = List.of("Perro", "Gato", "Ave", "Conejo", "Hamster", "Reptil");
    private static final List<String> RAZAS_PERRO = List.of("Labrador", "Bulldog Frances", "Poodle", "Pastor Aleman");
    private static final List<String> RAZAS_GATO = List.of("Persa", "Siames", "Comun Europeo");

    private final MascotaRepository mascotaRepository;
    private final Faker faker = new Faker(new Locale("es"));

    public DataLoader(MascotaRepository mascotaRepository) {
        this.mascotaRepository = mascotaRepository;
    }

    @Override
    public void run(String... args) {
        long actuales = mascotaRepository.count();
        if (actuales >= TOTAL_DESEADO) {
            log.info("Ya existen {} mascotas (>= {}), se omite la carga adicional con Faker", actuales, TOTAL_DESEADO);
            return;
        }
        long porGenerar = TOTAL_DESEADO - actuales;
        log.info("Generando {} mascotas adicionales con Faker...", porGenerar);
        for (int i = 0; i < porGenerar; i++) {
            String especie = ESPECIES.get(i % ESPECIES.size());
            Mascota mascota = new Mascota();
            mascota.setNombre(faker.cat().name());
            mascota.setEspecie(especie);
            mascota.setRaza(razaParaEspecie(especie));
            mascota.setFechaNacimiento(LocalDate.now().minusDays(faker.number().numberBetween(60, 3650)));
            mascota.setPeso(BigDecimal.valueOf(faker.number().randomDouble(2, 1, 60)));
            mascota.setIdCliente((long) (i % 5) + 1);
            mascota.setActivo(true);
            mascotaRepository.save(mascota);
        }
        log.info("Total de mascotas luego de la carga con Faker: {}", mascotaRepository.count());
    }

    private String razaParaEspecie(String especie) {
        if (especie.equals("Perro")) {
            return RAZAS_PERRO.get(faker.number().numberBetween(0, RAZAS_PERRO.size()));
        } else if (especie.equals("Gato")) {
            return RAZAS_GATO.get(faker.number().numberBetween(0, RAZAS_GATO.size()));
        }
        return "Mestizo";
    }
}
