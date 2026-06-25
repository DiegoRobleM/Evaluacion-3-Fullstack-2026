package Veterinaria.Facturacion.config;

import Veterinaria.Facturacion.Model.EstadoFactura;
import Veterinaria.Facturacion.Model.Factura;
import Veterinaria.Facturacion.Repository.FacturaRepository;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Carga facturas de prueba con Faker (insercion directa vía repository,
 * sin pasar por las validaciones contra otros microservicios).
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final FacturaRepository facturaRepository;
    private final Faker faker = new Faker(new Locale("es"));
    private static final List<String> METODOS_PAGO = List.of("Efectivo", "Debito", "Credito", "Transferencia");

    public DataLoader(FacturaRepository facturaRepository) {
        this.facturaRepository = facturaRepository;
    }

    @Override
    public void run(String... args) {
        if (facturaRepository.count() > 0) {
            log.info("La tabla facturas ya tiene datos, se omite la carga con Faker");
            return;
        }

        log.info("Generando facturas de prueba con Faker...");
        for (int i = 1; i <= 8; i++) {
            BigDecimal neto = BigDecimal.valueOf(faker.number().numberBetween(5000, 80000));
            BigDecimal iva = neto.multiply(BigDecimal.valueOf(0.19)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal total = neto.add(iva).setScale(2, RoundingMode.HALF_UP);

            Factura factura = new Factura();
            factura.setIdCliente((long) faker.number().numberBetween(1, 6));
            factura.setIdConsulta((long) i); // 1 a 1 con la consulta, respeta la unicidad
            factura.setIdServicio((long) faker.number().numberBetween(1, 10));
            factura.setMontoNeto(neto.setScale(2, RoundingMode.HALF_UP));
            factura.setIva(iva);
            factura.setMontoTotal(total);
            factura.setMetodoPago(METODOS_PAGO.get(faker.number().numberBetween(0, METODOS_PAGO.size())));
            factura.setFechaEmision(LocalDate.now().minusDays(faker.number().numberBetween(0, 60)));
            factura.setEstado(EstadoFactura.PENDIENTE);
            facturaRepository.save(factura);
        }
        log.info("Se generaron {} facturas de prueba", facturaRepository.count());
    }
}
