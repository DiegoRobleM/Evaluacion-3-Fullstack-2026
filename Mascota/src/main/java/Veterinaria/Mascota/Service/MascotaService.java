package Veterinaria.Mascota.Service;

import Veterinaria.Mascota.DTO.MascotaRequest;
import Veterinaria.Mascota.Exception.MascotaNoEncontradaException;
import Veterinaria.Mascota.Model.Mascota;
import Veterinaria.Mascota.Repository.MascotaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

@Service
public class MascotaService {

    private static final Logger log = LoggerFactory.getLogger(MascotaService.class);

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private WebClient clienteWebClient;

    // Retorna todas las mascotas activas
    public List<Mascota> listarTodas() {
        log.info("Listando todas las mascotas activas");
        List<Mascota> mascotas = mascotaRepository.findByActivoTrue();
        log.info("Total de mascotas activas: {}", mascotas.size());
        return mascotas;
    }

    // Busca una mascota por ID
    public Mascota buscarPorId(Long id) {
        log.info("Buscando mascota con id: {}", id);
        return mascotaRepository.findById(id).orElseThrow(() -> {
            log.warn("Mascota no encontrada con id: {}", id);
            return new MascotaNoEncontradaException("Mascota no encontrada con id: " + id);
        });
    }

    // Retorna todas las mascotas de un cliente
    public List<Mascota> listarPorCliente(Long idCliente) {
        log.info("Listando mascotas del cliente con id: {}", idCliente);
        // Verificar que el cliente existe consultando el microservicio Cliente
        verificarClienteExiste(idCliente);
        List<Mascota> mascotas = mascotaRepository.findByIdClienteAndActivoTrue(idCliente);
        log.info("Mascotas encontradas para cliente {}: {}", idCliente, mascotas.size());
        return mascotas;
    }

    // Guarda una nueva mascota
    public Mascota guardar(MascotaRequest request) {
        log.info("Guardando nueva mascota '{}' para cliente id: {}", request.getNombre(), request.getIdCliente());

        // Verificar que el cliente existe en el microservicio Cliente
        verificarClienteExiste(request.getIdCliente());

        Mascota mascota = new Mascota();
        mascota.setNombre(request.getNombre());
        mascota.setEspecie(request.getEspecie());
        mascota.setRaza(request.getRaza());
        mascota.setFechaNacimiento(request.getFechaNacimiento());
        mascota.setPeso(request.getPeso());
        mascota.setIdCliente(request.getIdCliente());
        mascota.setActivo(true);

        Mascota guardada = mascotaRepository.save(mascota);
        log.info("Mascota guardada con id: {}", guardada.getId());
        return guardada;
    }

    // Actualiza los datos de una mascota
    public Mascota actualizar(Long id, MascotaRequest request) {
        log.info("Actualizando mascota con id: {}", id);

        Mascota existente = buscarPorId(id);
        existente.setNombre(request.getNombre());
        existente.setEspecie(request.getEspecie());
        existente.setRaza(request.getRaza());
        existente.setFechaNacimiento(request.getFechaNacimiento());
        existente.setPeso(request.getPeso());

        Mascota actualizada = mascotaRepository.save(existente);
        log.info("Mascota actualizada con id: {}", id);
        return actualizada;
    }

    // Elimina lógicamente una mascota (cambia activo a false)
    public void eliminar(Long id) {
        log.info("Eliminando (baja lógica) mascota con id: {}", id);

        Mascota mascota = buscarPorId(id);
        mascota.setActivo(false);
        mascotaRepository.save(mascota);
        log.info("Mascota con id: {} marcada como inactiva", id);
    }

    // Verifica que el cliente existe llamando al microservicio Cliente via WebClient
    private void verificarClienteExiste(Long idCliente) {
        try {
            clienteWebClient.get()
                    .uri("/api/v1/clientes/{id}", idCliente)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            log.info("Cliente con id {} verificado exitosamente", idCliente);
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Cliente con id {} no existe en el microservicio Cliente", idCliente);
            throw new IllegalArgumentException("No existe el cliente con id: " + idCliente);
        } catch (Exception e) {
            log.error("Error al verificar cliente id {}: {}", idCliente, e.getMessage());
            // Si el servicio de clientes no está disponible, permitir la operación con advertencia
            log.warn("No se pudo verificar el cliente. Continuando sin validación remota.");
        }
    }
}
