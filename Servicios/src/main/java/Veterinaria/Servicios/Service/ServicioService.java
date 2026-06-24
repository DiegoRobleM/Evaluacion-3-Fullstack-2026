package Veterinaria.Servicios.Service;

import Veterinaria.Servicios.DTO.ServicioRequest;
import Veterinaria.Servicios.Exception.ServicioNoEncontradoException;
import Veterinaria.Servicios.Model.Servicio;
import Veterinaria.Servicios.Repository.ServicioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServicioService {

    private static final Logger log = LoggerFactory.getLogger(ServicioService.class);

    @Autowired
    private ServicioRepository servicioRepository;

    // Retorna todos los servicios que se siguen ofreciendo
    public List<Servicio> listarTodos() {
        log.info("Listando todos los servicios activos");
        List<Servicio> servicios = servicioRepository.findByActivoTrue();
        log.info("Total de servicios activos: {}", servicios.size());
        return servicios;
    }

    // Busca un servicio por ID
    public Servicio buscarPorId(Long id) {
        log.info("Buscando servicio con id: {}", id);
        return servicioRepository.findById(id).orElseThrow(() -> {
            log.warn("Servicio no encontrado con id: {}", id);
            return new ServicioNoEncontradoException("Servicio no encontrado con id: " + id);
        });
    }

    // Busqueda parcial por nombre
    public List<Servicio> buscarPorNombre(String nombre) {
        log.info("Buscando servicios que contengan: {}", nombre);
        return servicioRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre);
    }

    // Crea un nuevo servicio, validando que el nombre no este repetido
    public Servicio guardar(ServicioRequest request) {
        log.info("Guardando nuevo servicio: {}", request.getNombre());

        if (servicioRepository.existsByNombre(request.getNombre())) {
            log.warn("Ya existe un servicio con el nombre: {}", request.getNombre());
            throw new IllegalArgumentException("Ya existe un servicio con el nombre: " + request.getNombre());
        }

        Servicio servicio = new Servicio();
        servicio.setNombre(request.getNombre());
        servicio.setDescripcion(request.getDescripcion());
        servicio.setPrecio(request.getPrecio());
        servicio.setDuracionMinutos(request.getDuracionMinutos());
        servicio.setActivo(true);

        Servicio guardado = servicioRepository.save(servicio);
        log.info("Servicio guardado con id: {}", guardado.getId());
        return guardado;
    }

    // Actualiza un servicio existente
    public Servicio actualizar(Long id, ServicioRequest request) {
        log.info("Actualizando servicio con id: {}", id);
        Servicio existente = buscarPorId(id);

        existente.setNombre(request.getNombre());
        existente.setDescripcion(request.getDescripcion());
        existente.setPrecio(request.getPrecio());
        existente.setDuracionMinutos(request.getDuracionMinutos());

        Servicio actualizado = servicioRepository.save(existente);
        log.info("Servicio actualizado con id: {}", id);
        return actualizado;
    }

    // Baja logica: el servicio deja de ofrecerse
    public void eliminar(Long id) {
        log.info("Descontinuando servicio con id: {}", id);
        Servicio servicio = buscarPorId(id);
        servicio.setActivo(false);
        servicioRepository.save(servicio);
        log.info("Servicio con id: {} marcado como inactivo", id);
    }
}
