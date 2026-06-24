package Veterinaria.Citas.Service;

import Veterinaria.Citas.DTO.CambioEstadoRequest;
import Veterinaria.Citas.DTO.CitaRequest;
import Veterinaria.Citas.Exception.CitaNoEncontradaException;
import Veterinaria.Citas.Model.Cita;
import Veterinaria.Citas.Model.EstadoCita;
import Veterinaria.Citas.Repository.CitaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Service
public class CitaService {

    private static final Logger log = LoggerFactory.getLogger(CitaService.class);

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    @Qualifier("mascotaWebClient")
    private WebClient mascotaWebClient;

    @Autowired
    @Qualifier("trabajadorWebClient")
    private WebClient trabajadorWebClient;

    public List<Cita> listarTodas() {
        log.info("Listando todas las citas");
        return citaRepository.findAll();
    }

    public Cita buscarPorId(Long id) {
        log.info("Buscando cita con id: {}", id);
        return citaRepository.findById(id).orElseThrow(() -> {
            log.warn("Cita no encontrada con id: {}", id);
            return new CitaNoEncontradaException("Cita no encontrada con id: " + id);
        });
    }

    public List<Cita> listarPorMascota(Long idMascota) {
        log.info("Buscando citas de la mascota: {}", idMascota);
        return citaRepository.findByIdMascota(idMascota);
    }

    public List<Cita> listarPorTrabajador(Long idTrabajador) {
        log.info("Buscando citas del trabajador: {}", idTrabajador);
        return citaRepository.findByIdTrabajador(idTrabajador);
    }

    /**
     * Crea una nueva cita. Reglas de negocio:
     * 1) La mascota y el trabajador deben existir (se valida via WebClient).
     * 2) No puede haber dos citas activas (no canceladas) para el mismo
     *    trabajador en la misma fecha y hora exacta (prevencion de choque de horario).
     */
    public Cita guardar(CitaRequest request) {
        log.info("Creando cita para mascota {} con trabajador {} el {}",
                request.getIdMascota(), request.getIdTrabajador(), request.getFechaHora());

        verificarMascotaExiste(request.getIdMascota());
        verificarTrabajadorExiste(request.getIdTrabajador());

        List<Cita> choques = citaRepository.findByIdTrabajadorAndFechaHoraAndEstadoNot(
                request.getIdTrabajador(), request.getFechaHora(), EstadoCita.CANCELADA);
        if (!choques.isEmpty()) {
            log.warn("El trabajador {} ya tiene una cita agendada el {}",
                    request.getIdTrabajador(), request.getFechaHora());
            throw new IllegalArgumentException(
                    "El trabajador ya tiene una cita agendada en esa fecha y hora");
        }

        Cita cita = new Cita();
        cita.setIdMascota(request.getIdMascota());
        cita.setIdTrabajador(request.getIdTrabajador());
        cita.setFechaHora(request.getFechaHora());
        cita.setMotivo(request.getMotivo());
        cita.setEstado(EstadoCita.PENDIENTE);

        Cita guardada = citaRepository.save(cita);
        log.info("Cita guardada con id: {}", guardada.getId());
        return guardada;
    }

    public Cita cambiarEstado(Long id, CambioEstadoRequest request) {
        log.info("Cambiando estado de la cita {} a {}", id, request.getEstado());
        Cita cita = buscarPorId(id);
        cita.setEstado(request.getEstado());
        Cita actualizada = citaRepository.save(cita);
        log.info("Cita {} actualizada a estado {}", id, actualizada.getEstado());
        return actualizada;
    }

    public void eliminar(Long id) {
        log.info("Cancelando cita con id: {}", id);
        Cita cita = buscarPorId(id);
        cita.setEstado(EstadoCita.CANCELADA);
        citaRepository.save(cita);
        log.info("Cita {} marcada como cancelada", id);
    }

    // Verifica que la mascota exista llamando al microservicio Mascota
    private void verificarMascotaExiste(Long idMascota) {
        try {
            mascotaWebClient.get()
                    .uri("/api/v1/mascotas/{id}", idMascota)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            log.warn("La mascota {} no existe", idMascota);
            throw new IllegalArgumentException("La mascota con id " + idMascota + " no existe");
        } catch (Exception ex) {
            log.warn("No se pudo validar la mascota {} (microservicio Mascota no disponible): {}",
                    idMascota, ex.getMessage());
        }
    }

    // Verifica que el trabajador exista llamando al microservicio Trabajador
    private void verificarTrabajadorExiste(Long idTrabajador) {
        try {
            trabajadorWebClient.get()
                    .uri("/api/v1/trabajadores/{id}", idTrabajador)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            log.warn("El trabajador {} no existe", idTrabajador);
            throw new IllegalArgumentException("El trabajador con id " + idTrabajador + " no existe");
        } catch (Exception ex) {
            log.warn("No se pudo validar el trabajador {} (microservicio Trabajador no disponible): {}",
                    idTrabajador, ex.getMessage());
        }
    }
}
