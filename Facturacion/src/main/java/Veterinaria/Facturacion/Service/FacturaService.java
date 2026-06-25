package Veterinaria.Facturacion.Service;

import Veterinaria.Facturacion.DTO.FacturaRequest;
import Veterinaria.Facturacion.DTO.ServicioResponse;
import Veterinaria.Facturacion.Exception.FacturaNoEncontradaException;
import Veterinaria.Facturacion.Model.EstadoFactura;
import Veterinaria.Facturacion.Model.Factura;
import Veterinaria.Facturacion.Repository.FacturaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class FacturaService {

    private static final Logger log = LoggerFactory.getLogger(FacturaService.class);
    private static final BigDecimal TASA_IVA = BigDecimal.valueOf(0.19);

    @Autowired
    private FacturaRepository facturaRepository;

    @Autowired
    @Qualifier("clienteWebClient")
    private WebClient clienteWebClient;

    @Autowired
    @Qualifier("consultaWebClient")
    private WebClient consultaWebClient;

    @Autowired
    @Qualifier("servicioWebClient")
    private WebClient servicioWebClient;

    public List<Factura> listarTodas() {
        log.info("Listando todas las facturas");
        return facturaRepository.findAll();
    }

    public Factura buscarPorId(Long id) {
        log.info("Buscando factura con id: {}", id);
        return facturaRepository.findById(id).orElseThrow(() -> {
            log.warn("Factura no encontrada con id: {}", id);
            return new FacturaNoEncontradaException("Factura no encontrada con id: " + id);
        });
    }

    public List<Factura> listarPorCliente(Long idCliente) {
        log.info("Buscando facturas del cliente: {}", idCliente);
        return facturaRepository.findByIdCliente(idCliente);
    }

    /**
     * Emite una nueva factura. Reglas de negocio:
     * 1) Una consulta solo puede facturarse una vez (idConsulta es unico).
     * 2) El cliente y la consulta deben existir.
     * 3) El monto neto es un campo calculado: se obtiene el precio real del
     *    servicio en el microservicio Servicios, y a partir de ese precio se
     *    calculan el IVA (19%) y el monto total.
     */
    public Factura guardar(FacturaRequest request) {
        log.info("Emitiendo factura para la consulta {} del cliente {}",
                request.getIdConsulta(), request.getIdCliente());

        if (facturaRepository.existsByIdConsulta(request.getIdConsulta())) {
            log.warn("Ya existe una factura para la consulta {}", request.getIdConsulta());
            throw new IllegalArgumentException("Ya existe una factura para la consulta con id: " + request.getIdConsulta());
        }

        verificarClienteExiste(request.getIdCliente());
        verificarConsultaExiste(request.getIdConsulta());
        BigDecimal montoNeto = obtenerPrecioServicio(request.getIdServicio());

        BigDecimal iva = montoNeto.multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal montoTotal = montoNeto.add(iva).setScale(2, RoundingMode.HALF_UP);

        Factura factura = new Factura();
        factura.setIdCliente(request.getIdCliente());
        factura.setIdConsulta(request.getIdConsulta());
        factura.setIdServicio(request.getIdServicio());
        factura.setMontoNeto(montoNeto.setScale(2, RoundingMode.HALF_UP));
        factura.setIva(iva);
        factura.setMontoTotal(montoTotal);
        factura.setMetodoPago(request.getMetodoPago());
        factura.setFechaEmision(LocalDate.now());
        factura.setEstado(EstadoFactura.PENDIENTE);

        Factura guardada = facturaRepository.save(factura);
        log.info("Factura guardada con id: {} - monto total: {}", guardada.getId(), guardada.getMontoTotal());
        return guardada;
    }

    public Factura marcarComoPagada(Long id) {
        log.info("Marcando factura {} como pagada", id);
        Factura factura = buscarPorId(id);
        factura.setEstado(EstadoFactura.PAGADA);
        Factura actualizada = facturaRepository.save(factura);
        log.info("Factura {} marcada como pagada", id);
        return actualizada;
    }

    public Factura anular(Long id) {
        log.info("Anulando factura {}", id);
        Factura factura = buscarPorId(id);
        factura.setEstado(EstadoFactura.ANULADA);
        Factura actualizada = facturaRepository.save(factura);
        log.info("Factura {} anulada", id);
        return actualizada;
    }

    private void verificarClienteExiste(Long idCliente) {
        try {
            clienteWebClient.get()
                    .uri("/api/v1/clientes/{id}", idCliente)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            log.warn("El cliente {} no existe", idCliente);
            throw new IllegalArgumentException("El cliente con id " + idCliente + " no existe");
        } catch (Exception ex) {
            log.warn("No se pudo validar el cliente {} (microservicio Cliente no disponible): {}",
                    idCliente, ex.getMessage());
        }
    }

    private void verificarConsultaExiste(Long idConsulta) {
        try {
            consultaWebClient.get()
                    .uri("/api/v1/consultas/{id}", idConsulta)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            log.warn("La consulta {} no existe", idConsulta);
            throw new IllegalArgumentException("La consulta con id " + idConsulta + " no existe");
        } catch (Exception ex) {
            log.warn("No se pudo validar la consulta {} (microservicio Consultas no disponible): {}",
                    idConsulta, ex.getMessage());
        }
    }

    // Obtiene el precio real del servicio facturado. Si el servicio no existe,
    // se rechaza la factura; si el microservicio Servicios no responde, se
    // continua con monto 0 (fail-open) dejando registro del problema en el log.
    private BigDecimal obtenerPrecioServicio(Long idServicio) {
        try {
            ServicioResponse servicio = servicioWebClient.get()
                    .uri("/api/v1/servicios/{id}", idServicio)
                    .retrieve()
                    .bodyToMono(ServicioResponse.class)
                    .block();
            return servicio != null && servicio.getPrecio() != null ? servicio.getPrecio() : BigDecimal.ZERO;
        } catch (WebClientResponseException.NotFound ex) {
            log.warn("El servicio {} no existe", idServicio);
            throw new IllegalArgumentException("El servicio con id " + idServicio + " no existe");
        } catch (Exception ex) {
            log.warn("No se pudo obtener el precio del servicio {} (microservicio Servicios no disponible): {}",
                    idServicio, ex.getMessage());
            return BigDecimal.ZERO;
        }
    }
}
