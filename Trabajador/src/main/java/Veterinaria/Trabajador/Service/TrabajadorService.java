package Veterinaria.Trabajador.Service;

import Veterinaria.Trabajador.DTO.TrabajadorRequest;
import Veterinaria.Trabajador.Exception.TrabajadorNoEncontradoException;
import Veterinaria.Trabajador.Model.Trabajador;
import Veterinaria.Trabajador.Repository.TrabajadorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrabajadorService {

    private static final Logger log = LoggerFactory.getLogger(TrabajadorService.class);

    @Autowired
    private TrabajadorRepository trabajadorRepository;

    // Retorna todos los trabajadores activos
    public List<Trabajador> listarTodos() {
        log.info("Listando todos los trabajadores activos");
        List<Trabajador> lista = trabajadorRepository.findByActivoTrue();
        log.info("Total de trabajadores activos: {}", lista.size());
        return lista;
    }

    // Busca un trabajador por ID
    public Trabajador buscarPorId(Long id) {
        log.info("Buscando trabajador con id: {}", id);
        return trabajadorRepository.findById(id).orElseThrow(() -> {
            log.warn("Trabajador no encontrado con id: {}", id);
            return new TrabajadorNoEncontradoException("Trabajador no encontrado con id: " + id);
        });
    }

    // Busca trabajadores por cargo
    public List<Trabajador> buscarPorCargo(String cargo) {
        log.info("Buscando trabajadores con cargo: {}", cargo);
        return trabajadorRepository.findByCargo(cargo);
    }

    // Guarda un nuevo trabajador
    public Trabajador guardar(TrabajadorRequest request) {
        log.info("Guardando nuevo trabajador con RUT: {}", request.getRut());

        if (trabajadorRepository.existsByRut(request.getRut())) {
            log.warn("Ya existe un trabajador con RUT: {}", request.getRut());
            throw new IllegalArgumentException("Ya existe un trabajador con el RUT: " + request.getRut());
        }
        if (trabajadorRepository.existsByEmail(request.getEmail())) {
            log.warn("Ya existe un trabajador con email: {}", request.getEmail());
            throw new IllegalArgumentException("Ya existe un trabajador con el email: " + request.getEmail());
        }

        Trabajador trabajador = new Trabajador();
        trabajador.setNombre(request.getNombre());
        trabajador.setRut(request.getRut());
        trabajador.setCargo(request.getCargo());
        trabajador.setEspecialidad(request.getEspecialidad());
        trabajador.setTelefono(request.getTelefono());
        trabajador.setEmail(request.getEmail());
        trabajador.setFechaContratacion(request.getFechaContratacion());
        trabajador.setActivo(true);

        Trabajador guardado = trabajadorRepository.save(trabajador);
        log.info("Trabajador guardado con id: {}", guardado.getId());
        return guardado;
    }

    // Actualiza un trabajador existente
    public Trabajador actualizar(Long id, TrabajadorRequest request) {
        log.info("Actualizando trabajador con id: {}", id);
        Trabajador existente = buscarPorId(id);

        existente.setNombre(request.getNombre());
        existente.setCargo(request.getCargo());
        existente.setEspecialidad(request.getEspecialidad());
        existente.setTelefono(request.getTelefono());
        existente.setEmail(request.getEmail());
        existente.setFechaContratacion(request.getFechaContratacion());

        Trabajador actualizado = trabajadorRepository.save(existente);
        log.info("Trabajador actualizado con id: {}", id);
        return actualizado;
    }

    // Baja lógica: marca el trabajador como inactivo
    public void eliminar(Long id) {
        log.info("Dando de baja trabajador con id: {}", id);
        Trabajador trabajador = buscarPorId(id);
        trabajador.setActivo(false);
        trabajadorRepository.save(trabajador);
        log.info("Trabajador con id: {} marcado como inactivo", id);
    }
}
