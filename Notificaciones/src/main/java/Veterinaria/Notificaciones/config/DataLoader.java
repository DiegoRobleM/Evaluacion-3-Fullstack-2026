package Veterinaria.Notificaciones.config;

import Veterinaria.Notificaciones.Model.EstadoNotificacion;
import Veterinaria.Notificaciones.Model.Notificacion;
import Veterinaria.Notificaciones.Model.TipoNotificacion;
import Veterinaria.Notificaciones.Repository.NotificacionRepository;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Locale;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final NotificacionRepository notificacionRepository;
    private final Faker faker = new Faker(new Locale("es"));
    private static final TipoNotificacion[] TIPOS = TipoNotificacion.values();

    public DataLoader(NotificacionRepository notificacionRepository) {
        this.notificacionRepository = notificacionRepository;
    }

    @Override
    public void run(String... args) {
        if (notificacionRepository.count() > 0) {
            log.info("La tabla notificaciones ya tiene datos, se omite la carga con Faker");
            return;
        }

        log.info("Generando notificaciones de prueba con Faker...");
        for (int i = 0; i < 10; i++) {
            Notificacion notificacion = new Notificacion();
            notificacion.setIdCliente((long) faker.number().numberBetween(1, 6));
            notificacion.setTitulo(faker.book().title());
            notificacion.setMensaje(faker.text().text(30, 150).replace("\n", " "));
            notificacion.setTipo(TIPOS[faker.number().numberBetween(0, TIPOS.length)]);
            notificacion.setEstado(EstadoNotificacion.PENDIENTE);
            notificacion.setFechaCreacion(LocalDateTime.now().minusDays(faker.number().numberBetween(0, 15)));
            notificacion.setFechaEnvio(null);
            notificacionRepository.save(notificacion);
        }
        log.info("Se generaron {} notificaciones de prueba", notificacionRepository.count());
    }
}
