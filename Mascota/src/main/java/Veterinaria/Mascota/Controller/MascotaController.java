package Veterinaria.Mascota.Controller;

import Veterinaria.Mascota.DTO.MascotaRequest;
import Veterinaria.Mascota.Model.Mascota;
import Veterinaria.Mascota.Service.MascotaService;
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
@RequestMapping("/api/v1/mascotas")
@CrossOrigin(origins = "*")
@Tag(name = "Mascotas", description = "Mascotas registradas y su relacion con el cliente propietario (microservicio Cliente)")
public class MascotaController {

    private static final Logger log = LoggerFactory.getLogger(MascotaController.class);

    @Autowired
    private MascotaService mascotaService;

    @Operation(summary = "Lista las mascotas activas")
    @GetMapping
    public ResponseEntity<List<Mascota>> listarTodas() {
        log.info("GET /api/v1/mascotas - Listando mascotas activas");
        return ResponseEntity.ok(mascotaService.listarTodas());
    }

    @Operation(summary = "Busca una mascota por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una mascota con ese ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Mascota> buscarPorId(@PathVariable Long id) {
        log.info("GET /api/v1/mascotas/{}", id);
        return ResponseEntity.ok(mascotaService.buscarPorId(id));
    }

    @Operation(summary = "Lista las mascotas de un cliente", description = "Valida la existencia del cliente llamando al microservicio Cliente via Eureka")
    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<Mascota>> listarPorCliente(@PathVariable Long idCliente) {
        log.info("GET /api/v1/mascotas/cliente/{}", idCliente);
        return ResponseEntity.ok(mascotaService.listarPorCliente(idCliente));
    }

    @Operation(summary = "Registra una nueva mascota", description = "Verifica que el cliente propietario exista antes de guardar")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mascota creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o cliente inexistente")
    })
    @PostMapping
    public ResponseEntity<Mascota> guardar(@Valid @RequestBody MascotaRequest request) {
        log.info("POST /api/v1/mascotas - Creando mascota '{}'", request.getNombre());
        return new ResponseEntity<>(mascotaService.guardar(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualiza los datos de una mascota")
    @PutMapping("/{id}")
    public ResponseEntity<Mascota> actualizar(@PathVariable Long id,
                                               @Valid @RequestBody MascotaRequest request) {
        log.info("PUT /api/v1/mascotas/{}", id);
        return ResponseEntity.ok(mascotaService.actualizar(id, request));
    }

    @Operation(summary = "Da de baja una mascota (baja logica)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/mascotas/{}", id);
        mascotaService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Mascota dada de baja correctamente"));
    }
}
