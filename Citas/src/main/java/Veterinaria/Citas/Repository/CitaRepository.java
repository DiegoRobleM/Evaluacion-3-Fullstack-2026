package Veterinaria.Citas.Repository;

import Veterinaria.Citas.Model.Cita;
import Veterinaria.Citas.Model.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByIdMascota(Long idMascota);

    List<Cita> findByIdTrabajador(Long idTrabajador);

    // Para validar que un trabajador no tenga dos citas a la misma hora exacta
    List<Cita> findByIdTrabajadorAndFechaHoraAndEstadoNot(Long idTrabajador, LocalDateTime fechaHora, EstadoCita estado);
}
