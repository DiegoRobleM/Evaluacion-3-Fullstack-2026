package Veterinaria.FichasMedicas.Repository;

import Veterinaria.FichasMedicas.Model.FichaMedica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FichaMedicaRepository extends JpaRepository<FichaMedica, Long> {

    // Busca la ficha médica de una mascota específica (relación 1-a-1)
    Optional<FichaMedica> findByIdMascota(Long idMascota);

    // Verifica si ya existe ficha para una mascota
    boolean existsByIdMascota(Long idMascota);
}
