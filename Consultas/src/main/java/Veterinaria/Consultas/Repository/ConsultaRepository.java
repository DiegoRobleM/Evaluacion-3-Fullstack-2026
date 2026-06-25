package Veterinaria.Consultas.Repository;

import Veterinaria.Consultas.Model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    // Consultas de una mascota específica
    List<Consulta> findByIdMascota(Long idMascota);

    // Consultas atendidas por un trabajador específico
    List<Consulta> findByIdTrabajador(Long idTrabajador);

    // Consultas por estado
    List<Consulta> findByEstado(String estado);

    // Consultas en una fecha específica
    List<Consulta> findByFechaConsulta(LocalDate fechaConsulta);

    // Consultas de una mascota con un estado específico
    List<Consulta> findByIdMascotaAndEstado(Long idMascota, String estado);
}
