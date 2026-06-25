package Veterinaria.FichasMedicas.config;

import Veterinaria.FichasMedicas.Model.FichaMedica;
import Veterinaria.FichasMedicas.Repository.FichaMedicaRepository;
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
 * Genera fichas medicas adicionales con Faker al iniciar la aplicacion.
 * Flyway ya crea 5 fichas (una por cada mascota, id_mascota 1 a 5) en
 * V1__init_fichas_medicas.sql; este componente solo agrega registros nuevos
 * hasta llegar a TOTAL_DESEADO, sin tocar los datos ya evaluados en la
 * Evaluacion 2. Como la relacion mascota-ficha es 1 a 1 (id_mascota es
 * UNIQUE), las fichas nuevas usan id_mascota = 6 en adelante (la mascota 6
 * existe desde el seed original de Mascota y aun no tiene ficha asociada).
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);
    private static final long TOTAL_DESEADO = 9;
    private static final long ID_MASCOTA_INICIAL = 6;
    private static final List<String> GRUPOS_SANGUINEOS = List.of("DEA 1.1+", "DEA 1.1-", "A", "B", "AB");

    private final FichaMedicaRepository fichaMedicaRepository;
    private final Faker faker = new Faker(new Locale("es"));

    public DataLoader(FichaMedicaRepository fichaMedicaRepository) {
        this.fichaMedicaRepository = fichaMedicaRepository;
    }

    @Override
    public void run(String... args) {
        long actuales = fichaMedicaRepository.count();
        if (actuales >= TOTAL_DESEADO) {
            log.info("Ya existen {} fichas medicas (>= {}), se omite la carga adicional con Faker", actuales, TOTAL_DESEADO);
            return;
        }
        long porGenerar = TOTAL_DESEADO - actuales;
        log.info("Generando {} fichas medicas adicionales con Faker...", porGenerar);
        for (int i = 0; i < porGenerar; i++) {
            long idMascota = ID_MASCOTA_INICIAL + i;
            if (fichaMedicaRepository.existsByIdMascota(idMascota)) {
                continue;
            }
            FichaMedica ficha = new FichaMedica();
            ficha.setIdMascota(idMascota);
            ficha.setIdConsultaUltima(null);
            ficha.setGrupoSanguineo(GRUPOS_SANGUINEOS.get(i % GRUPOS_SANGUINEOS.size()));
            ficha.setAlergias(faker.bool().bool() ? faker.medical().diseaseName() : "Sin alergias conocidas");
            ficha.setEnfermedadesCronicas(faker.bool().bool() ? faker.medical().diseaseName() : "Ninguna");
            ficha.setMedicamentosActuales("Ninguno");
            ficha.setVacunas("Antirrabica, Polivalente");
            ficha.setPesoActual(BigDecimal.valueOf(faker.number().randomDouble(2, 1, 60)));
            ficha.setFechaUltimaActualizacion(LocalDate.now().minusDays(faker.number().numberBetween(1, 180)));
            ficha.setObservacionesGenerales(faker.text().text(20, 80).replace("\n", " "));
            fichaMedicaRepository.save(ficha);
        }
        log.info("Total de fichas medicas luego de la carga con Faker: {}", fichaMedicaRepository.count());
    }
}
