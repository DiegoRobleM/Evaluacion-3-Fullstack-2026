package Veterinaria.Facturacion.Repository;

import Veterinaria.Facturacion.Model.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacturaRepository extends JpaRepository<Factura, Long> {

    boolean existsByIdConsulta(Long idConsulta);

    List<Factura> findByIdCliente(Long idCliente);
}
