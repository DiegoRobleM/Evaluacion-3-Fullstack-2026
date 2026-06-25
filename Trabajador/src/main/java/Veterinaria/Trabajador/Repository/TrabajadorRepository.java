package Veterinaria.Trabajador.Repository;

import Veterinaria.Trabajador.Model.Trabajador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrabajadorRepository extends JpaRepository<Trabajador, Long> {

    // Buscar por RUT
    Optional<Trabajador> findByRut(String rut);

    // Buscar por cargo
    List<Trabajador> findByCargo(String cargo);

    // Buscar trabajadores activos
    List<Trabajador> findByActivoTrue();

    // Verificar si existe un RUT
    boolean existsByRut(String rut);

    // Verificar si existe un email
    boolean existsByEmail(String email);
}
