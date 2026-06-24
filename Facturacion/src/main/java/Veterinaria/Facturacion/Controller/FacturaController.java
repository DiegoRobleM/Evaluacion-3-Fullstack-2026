package Veterinaria.Facturacion.Controller;

import Veterinaria.Facturacion.DTO.FacturaRequest;
import Veterinaria.Facturacion.Model.Factura;
import Veterinaria.Facturacion.Service.FacturaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/facturas")
@CrossOrigin(origins = "*")
@Tag(name = "Facturacion", description = "Emision de boletas por consulta, con monto calculado automaticamente desde el precio del servicio")
public class FacturaController {

    private static final Logger log = LoggerFactory.getLogger(FacturaController.class);

    @Autowired
    private FacturaService facturaService;

    @Operation(summary = "Lista todas las facturas")
    @GetMapping
    public ResponseEntity<List<Factura>> listarTodas() {
        log.info("GET /api/v1/facturas");
        return ResponseEntity.ok(facturaService.listarTodas());
    }

    @Operation(summary = "Busca una factura por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Factura encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una factura con ese ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Factura> buscarPorId(@PathVariable Long id) {
        log.info("GET /api/v1/facturas/{}", id);
        return ResponseEntity.ok(facturaService.buscarPorId(id));
    }

    @Operation(summary = "Lista las facturas de un cliente")
    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<Factura>> listarPorCliente(@PathVariable Long idCliente) {
        log.info("GET /api/v1/facturas/cliente/{}", idCliente);
        return ResponseEntity.ok(facturaService.listarPorCliente(idCliente));
    }

    @Operation(summary = "Emite una nueva factura para una consulta",
            description = "El monto se calcula automaticamente segun el precio del servicio. Una consulta solo puede facturarse una vez")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Factura emitida correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos, entidad inexistente o consulta ya facturada")
    })
    @PostMapping
    public ResponseEntity<Factura> guardar(@Valid @RequestBody FacturaRequest request) {
        log.info("POST /api/v1/facturas");
        return new ResponseEntity<>(facturaService.guardar(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Marca una factura como pagada")
    @PatchMapping("/{id}/pagar")
    public ResponseEntity<Factura> marcarComoPagada(@PathVariable Long id) {
        log.info("PATCH /api/v1/facturas/{}/pagar", id);
        return ResponseEntity.ok(facturaService.marcarComoPagada(id));
    }

    @Operation(summary = "Anula una factura")
    @PatchMapping("/{id}/anular")
    public ResponseEntity<Factura> anular(@PathVariable Long id) {
        log.info("PATCH /api/v1/facturas/{}/anular", id);
        return ResponseEntity.ok(facturaService.anular(id));
    }
}
