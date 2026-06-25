package Veterinaria.Servicios.Repository;

import Veterinaria.Servicios.Model.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    // Servicios que se siguen ofreciendo
    List<Servicio> findByActivoTrue();

    // Busqueda por nombre exacto
    Optional<Servicio> findByNombre(String nombre);

    // Busqueda parcial de nombre, ignorando mayusculas/minusculas
    List<Servicio> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);

    // Verifica si ya existe un servicio con ese nombre
    boolean existsByNombre(String nombre);
}
