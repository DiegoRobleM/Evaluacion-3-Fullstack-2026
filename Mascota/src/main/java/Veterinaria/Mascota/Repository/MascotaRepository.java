package Veterinaria.Mascota.Repository;

import Veterinaria.Mascota.Model.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MascotaRepository extends JpaRepository<Mascota, Long> {

    // Obtiene todas las mascotas de un cliente específico
    List<Mascota> findByIdCliente(Long idCliente);

    // Obtiene mascotas activas de un cliente
    List<Mascota> findByIdClienteAndActivoTrue(Long idCliente);

    // Busca mascotas por especie
    List<Mascota> findByEspecie(String especie);

    // Busca mascotas activas
    List<Mascota> findByActivoTrue();
}
