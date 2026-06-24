package Veterinaria.Notificaciones.Service;

import Veterinaria.Notificaciones.DTO.CambioEstadoRequest;
import Veterinaria.Notificaciones.DTO.NotificacionRequest;
import Veterinaria.Notificaciones.Exception.NotificacionNoEncontradaException;
import Veterinaria.Notificaciones.Model.EstadoNotificacion;
import Veterinaria.Notificaciones.Model.Notificacion;
import Veterinaria.Notificaciones.Repository.NotificacionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    // Maquina de estados: desde cada estado, solo se permite avanzar a los
    // estados indicados. LEIDA y FALLIDA son estados finales (sin salida).
    private static final Map<EstadoNotificacion, Set<EstadoNotificacion>> TRANSICIONES_VALIDAS = Map.of(
            EstadoNotificacion.PENDIENTE, Set.of(EstadoNotificacion.ENVIADA, EstadoNotificacion.FALLIDA),
            EstadoNotificacion.ENVIADA, Set.of(EstadoNotificacion.LEIDA, EstadoNotificacion.FALLIDA),
            EstadoNotificacion.LEIDA, Set.of(),
            EstadoNotificacion.FALLIDA, Set.of()
    );

    @Autowired
    private NotificacionRepository notificacionRepository;

    @Autowired
    @Qualifier("clienteWebClient")
    private WebClient clienteWebClient;

    public List<Notificacion> listarTodas() {
        log.info("Listando todas las notificaciones");
        return notificacionRepository.findAll();
    }

    public Notificacion buscarPorId(Long id) {
        log.info("Buscando notificacion con id: {}", id);
        return notificacionRepository.findById(id).orElseThrow(() -> {
            log.warn("Notificacion no encontrada con id: {}", id);
            return new NotificacionNoEncontradaException("Notificacion no encontrada con id: " + id);
        });
    }

    public List<Notificacion> listarPorCliente(Long idCliente) {
        log.info("Buscando notificaciones del cliente: {}", idCliente);
        return notificacionRepository.findByIdCliente(idCliente);
    }

    public Notificacion guardar(NotificacionRequest request) {
        log.info("Creando notificacion para el cliente {}", request.getIdCliente());
        verificarClienteExiste(request.getIdCliente());

        Notificacion notificacion = new Notificacion();
        notificacion.setIdCliente(request.getIdCliente());
        notificacion.setTitulo(request.getTitulo());
        notificacion.setMensaje(request.getMensaje());
        notificacion.setTipo(request.getTipo());
        notificacion.setEstado(EstadoNotificacion.PENDIENTE);
        notificacion.setFechaCreacion(LocalDateTime.now());
        notificacion.setFechaEnvio(null);

        Notificacion guardada = notificacionRepository.save(notificacion);
        log.info("Notificacion guardada con id: {}", guardada.getId());
        return guardada;
    }

    /**
     * Cambia el estado de una notificacion respetando la maquina de estados:
     * PENDIENTE -> ENVIADA -> LEIDA, con FALLIDA como salida alternativa desde
     * PENDIENTE o ENVIADA. Cualquier otra transicion (ej. LEIDA -> ENVIADA)
     * se rechaza con un 400.
     */
    public Notificacion cambiarEstado(Long id, CambioEstadoRequest request) {
        Notificacion notificacion = buscarPorId(id);
        EstadoNotificacion actual = notificacion.getEstado();
        EstadoNotificacion nuevo = request.getEstado();

        log.info("Intentando transicion de notificacion {}: {} -> {}", id, actual, nuevo);

        if (!TRANSICIONES_VALIDAS.getOrDefault(actual, Set.of()).contains(nuevo)) {
            log.warn("Transicion invalida para la notificacion {}: {} -> {}", id, actual, nuevo);
            throw new IllegalArgumentException(
                    "Transicion de estado invalida: no se puede pasar de " + actual + " a " + nuevo);
        }

        notificacion.setEstado(nuevo);
        if (nuevo == EstadoNotificacion.ENVIADA) {
            notificacion.setFechaEnvio(LocalDateTime.now());
        }

        Notificacion actualizada = notificacionRepository.save(notificacion);
        log.info("Notificacion {} actualizada a estado {}", id, actualizada.getEstado());
        return actualizada;
    }

    private void verificarClienteExiste(Long idCliente) {
        try {
            clienteWebClient.get()
                    .uri("/api/v1/clientes/{id}", idCliente)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            log.warn("El cliente {} no existe", idCliente);
            throw new IllegalArgumentException("El cliente con id " + idCliente + " no existe");
        } catch (Exception ex) {
            log.warn("No se pudo validar el cliente {} (microservicio Cliente no disponible): {}",
                    idCliente, ex.getMessage());
        }
    }
}
