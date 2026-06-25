package Veterinaria.Inventario.Controller;

import Veterinaria.Inventario.DTO.AjusteStockRequest;
import Veterinaria.Inventario.DTO.ProductoRequest;
import Veterinaria.Inventario.Model.Producto;
import Veterinaria.Inventario.Service.ProductoService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/v1/inventario")
@CrossOrigin(origins = "*")
@Tag(name = "Inventario", description = "Control de stock de productos/insumos de la veterinaria, con prevencion de stock negativo")
public class ProductoController {

    private static final Logger log = LoggerFactory.getLogger(ProductoController.class);

    @Autowired
    private ProductoService productoService;

    @Operation(summary = "Lista todos los productos activos")
    @GetMapping
    public ResponseEntity<List<Producto>> listarTodos() {
        log.info("GET /api/v1/inventario");
        return ResponseEntity.ok(productoService.listarTodos());
    }

    @Operation(summary = "Lista productos cuyo stock llego al minimo (alerta de reposicion)")
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<Producto>> listarConStockBajo() {
        log.info("GET /api/v1/inventario/stock-bajo");
        return ResponseEntity.ok(productoService.listarConStockBajo());
    }

    @Operation(summary = "Busca un producto por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Producto> buscarPorId(@PathVariable Long id) {
        log.info("GET /api/v1/inventario/{}", id);
        return ResponseEntity.ok(productoService.buscarPorId(id));
    }

    @Operation(summary = "Registra un nuevo producto en el inventario")
    @PostMapping
    public ResponseEntity<Producto> guardar(@Valid @RequestBody ProductoRequest request) {
        log.info("POST /api/v1/inventario - Creando producto '{}'", request.getNombre());
        return new ResponseEntity<>(productoService.guardar(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualiza los datos de un producto (no modifica el stock)")
    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        log.info("PUT /api/v1/inventario/{}", id);
        return ResponseEntity.ok(productoService.actualizar(id, request));
    }

    @Operation(summary = "Ajusta el stock de un producto (ENTRADA o SALIDA)",
            description = "Regla de negocio: una SALIDA nunca puede dejar el stock en negativo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock ajustado correctamente"),
            @ApiResponse(responseCode = "400", description = "Stock insuficiente para realizar la salida")
    })
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Producto> ajustarStock(@PathVariable Long id, @Valid @RequestBody AjusteStockRequest request) {
        log.info("PATCH /api/v1/inventario/{}/stock", id);
        return ResponseEntity.ok(productoService.ajustarStock(id, request));
    }

    @Operation(summary = "Descontinua un producto (baja logica)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/inventario/{}", id);
        productoService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Producto descontinuado correctamente"));
    }
}
