package Veterinaria.Servicios.Controller;

import Veterinaria.Servicios.DTO.ServicioRequest;
import Veterinaria.Servicios.Model.Servicio;
import Veterinaria.Servicios.Service.ServicioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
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
@RequestMapping("/api/v1/servicios")
@CrossOrigin(origins = "*")
@Tag(name = "Servicios", description = "Catalogo de tratamientos/servicios que ofrece la veterinaria, con precio y duracion estimada")
public class ServicioController {

    private static final Logger log = LoggerFactory.getLogger(ServicioController.class);

    @Autowired
    private ServicioService servicioService;

    @Operation(summary = "Lista los servicios vigentes", description = "Retorna todos los servicios que actualmente se ofrecen (activo = true)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente",
                    content = @Content(mediaType = "application/json"))
    })
    @GetMapping
    public ResponseEntity<List<Servicio>> listarTodos() {
        log.info("GET /api/v1/servicios");
        return ResponseEntity.ok(servicioService.listarTodos());
    }

    @Operation(summary = "Busca un servicio por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Servicio encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un servicio con ese ID",
                    content = @Content(examples = @ExampleObject(value = "{\"estado\":404,\"mensaje\":\"Servicio no encontrado con id: 99\"}")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<Servicio> buscarPorId(@Parameter(description = "ID del servicio", example = "1") @PathVariable Long id) {
        log.info("GET /api/v1/servicios/{}", id);
        return ResponseEntity.ok(servicioService.buscarPorId(id));
    }

    @Operation(summary = "Busca servicios cuyo nombre contenga el texto indicado")
    @GetMapping("/buscar")
    public ResponseEntity<List<Servicio>> buscarPorNombre(@RequestParam String nombre) {
        log.info("GET /api/v1/servicios/buscar?nombre={}", nombre);
        return ResponseEntity.ok(servicioService.buscarPorNombre(nombre));
    }

    @Operation(summary = "Crea un nuevo servicio", description = "El nombre del servicio debe ser unico")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Servicio creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o nombre ya existente")
    })
    @PostMapping
    public ResponseEntity<Servicio> guardar(@Valid @RequestBody ServicioRequest request) {
        log.info("POST /api/v1/servicios - Creando servicio '{}'", request.getNombre());
        return new ResponseEntity<>(servicioService.guardar(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualiza un servicio existente")
    @PutMapping("/{id}")
    public ResponseEntity<Servicio> actualizar(@PathVariable Long id,
                                                @Valid @RequestBody ServicioRequest request) {
        log.info("PUT /api/v1/servicios/{}", id);
        return ResponseEntity.ok(servicioService.actualizar(id, request));
    }

    @Operation(summary = "Descontinua un servicio (baja logica)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/servicios/{}", id);
        servicioService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Servicio descontinuado correctamente"));
    }
}
