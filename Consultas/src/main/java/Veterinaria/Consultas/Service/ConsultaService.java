package Veterinaria.Consultas.Service;

import Veterinaria.Consultas.DTO.ConsultaRequest;
import Veterinaria.Consultas.Exception.ConsultaNoEncontradaException;
import Veterinaria.Consultas.Model.Consulta;
import Veterinaria.Consultas.Repository.ConsultaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ConsultaService {

    private static final Logger log = LoggerFactory.getLogger(ConsultaService.class);

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    @Qualifier("mascotaWebClient")
    private WebClient mascotaWebClient;

    @Autowired
    @Qualifier("trabajadorWebClient")
    private WebClient trabajadorWebClient;

    // Retorna todas las consultas
    public List<Consulta> listarTodas() {
        log.info("Listando todas las consultas");
        List<Consulta> consultas = consultaRepository.findAll();
        log.info("Total de consultas: {}", consultas.size());
        return consultas;
    }

    // Busca una consulta por ID
    public Consulta buscarPorId(Long id) {
        log.info("Buscando consulta con id: {}", id);
        return consultaRepository.findById(id).orElseThrow(() -> {
            log.warn("Consulta no encontrada con id: {}", id);
            return new ConsultaNoEncontradaException("Consulta no encontrada con id: " + id);
        });
    }

    // Consultas de una mascota específica
    public List<Consulta> listarPorMascota(Long idMascota) {
        log.info("Listando consultas de la mascota id: {}", idMascota);
        return consultaRepository.findByIdMascota(idMascota);
    }

    // Consultas atendidas por un trabajador
    public List<Consulta> listarPorTrabajador(Long idTrabajador) {
        log.info("Listando consultas del trabajador id: {}", idTrabajador);
        return consultaRepository.findByIdTrabajador(idTrabajador);
    }

    // Consultas por estado
    public List<Consulta> listarPorEstado(String estado) {
        log.info("Listando consultas con estado: {}", estado);
        return consultaRepository.findByEstado(estado);
    }

    // Consultas por fecha
    public List<Consulta> listarPorFecha(LocalDate fecha) {
        log.info("Listando consultas para la fecha: {}", fecha);
        return consultaRepository.findByFechaConsulta(fecha);
    }

    // Guarda una nueva consulta verificando mascota y trabajador
    public Consulta guardar(ConsultaRequest request) {
        log.info("Guardando nueva consulta para mascota id: {} con trabajador id: {}",
                request.getIdMascota(), request.getIdTrabajador());

        // Verificar que la mascota existe en el microservicio Mascota
        verificarMascotaExiste(request.getIdMascota());

        // Verificar que el trabajador existe en el microservicio Trabajador
        verificarTrabajadorExiste(request.getIdTrabajador());

        Consulta consulta = new Consulta();
        consulta.setIdMascota(request.getIdMascota());
        consulta.setIdTrabajador(request.getIdTrabajador());
        consulta.setFechaConsulta(request.getFechaConsulta());
        consulta.setHoraConsulta(request.getHoraConsulta());
        consulta.setMotivo(request.getMotivo());
        consulta.setDiagnostico(request.getDiagnostico());
        consulta.setTratamiento(request.getTratamiento());
        consulta.setEstado(request.getEstado() != null ? request.getEstado() : "PENDIENTE");
        consulta.setObservaciones(request.getObservaciones());

        Consulta guardada = consultaRepository.save(consulta);
        log.info("Consulta guardada con id: {}", guardada.getId());
        return guardada;
    }

    // Actualiza una consulta existente
    public Consulta actualizar(Long id, ConsultaRequest request) {
        log.info("Actualizando consulta con id: {}", id);
        Consulta existente = buscarPorId(id);

        existente.setFechaConsulta(request.getFechaConsulta());
        existente.setHoraConsulta(request.getHoraConsulta());
        existente.setMotivo(request.getMotivo());
        existente.setDiagnostico(request.getDiagnostico());
        existente.setTratamiento(request.getTratamiento());
        existente.setEstado(request.getEstado());
        existente.setObservaciones(request.getObservaciones());

        Consulta actualizada = consultaRepository.save(existente);
        log.info("Consulta actualizada con id: {}", id);
        return actualizada;
    }

    // Elimina físicamente una consulta
    public void eliminar(Long id) {
        log.info("Eliminando consulta con id: {}", id);
        if (!consultaRepository.existsById(id)) {
            log.warn("No existe consulta con id: {}", id);
            throw new ConsultaNoEncontradaException("Consulta no encontrada con id: " + id);
        }
        consultaRepository.deleteById(id);
        log.info("Consulta con id: {} eliminada correctamente", id);
    }

    // Verifica que la mascota existe llamando al microservicio Mascota
    private void verificarMascotaExiste(Long idMascota) {
        try {
            mascotaWebClient.get()
                    .uri("/api/v1/mascotas/{id}", idMascota)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            log.info("Mascota con id {} verificada exitosamente", idMascota);
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Mascota con id {} no existe", idMascota);
            throw new IllegalArgumentException("No existe la mascota con id: " + idMascota);
        } catch (Exception e) {
            log.error("Error al verificar mascota id {}: {}", idMascota, e.getMessage());
            log.warn("No se pudo verificar la mascota. Continuando sin validación remota.");
        }
    }

    // Verifica que el trabajador existe llamando al microservicio Trabajador
    private void verificarTrabajadorExiste(Long idTrabajador) {
        try {
            trabajadorWebClient.get()
                    .uri("/api/v1/trabajadores/{id}", idTrabajador)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            log.info("Trabajador con id {} verificado exitosamente", idTrabajador);
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Trabajador con id {} no existe", idTrabajador);
            throw new IllegalArgumentException("No existe el trabajador con id: " + idTrabajador);
        } catch (Exception e) {
            log.error("Error al verificar trabajador id {}: {}", idTrabajador, e.getMessage());
            log.warn("No se pudo verificar el trabajador. Continuando sin validación remota.");
        }
    }
}
