package Veterinaria.Inventario.Repository;

import Veterinaria.Inventario.Model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByActivoTrue();

    boolean existsByNombre(String nombre);

    // Productos cuyo stock actual ya llego (o esta bajo) el stock minimo
    List<Producto> findByActivoTrueAndStockActualLessThanEqual(Integer stockMinimo);
}
