package Veterinaria.Citas.Controller;

import Veterinaria.Citas.DTO.CambioEstadoRequest;
import Veterinaria.Citas.DTO.CitaRequest;
import Veterinaria.Citas.Model.Cita;
import Veterinaria.Citas.Service.CitaService;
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
@RequestMapping("/api/v1/citas")
@CrossOrigin(origins = "*")
@Tag(name = "Citas", description = "Agendamiento de horas, valida disponibilidad del trabajador y existencia de la mascota")
public class CitaController {

    private static final Logger log = LoggerFactory.getLogger(CitaController.class);

    @Autowired
    private CitaService citaService;

    @Operation(summary = "Lista todas las citas")
    @GetMapping
    public ResponseEntity<List<Cita>> listarTodas() {
        log.info("GET /api/v1/citas");
        return ResponseEntity.ok(citaService.listarTodas());
    }

    @Operation(summary = "Busca una cita por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una cita con ese ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Cita> buscarPorId(@PathVariable Long id) {
        log.info("GET /api/v1/citas/{}", id);
        return ResponseEntity.ok(citaService.buscarPorId(id));
    }

    @Operation(summary = "Lista las citas de una mascota")
    @GetMapping("/mascota/{idMascota}")
    public ResponseEntity<List<Cita>> listarPorMascota(@PathVariable Long idMascota) {
        log.info("GET /api/v1/citas/mascota/{}", idMascota);
        return ResponseEntity.ok(citaService.listarPorMascota(idMascota));
    }

    @Operation(summary = "Lista las citas de un trabajador")
    @GetMapping("/trabajador/{idTrabajador}")
    public ResponseEntity<List<Cita>> listarPorTrabajador(@PathVariable Long idTrabajador) {
        log.info("GET /api/v1/citas/trabajador/{}", idTrabajador);
        return ResponseEntity.ok(citaService.listarPorTrabajador(idTrabajador));
    }

    @Operation(summary = "Agenda una nueva cita",
            description = "Valida que la mascota y el trabajador existan, y que el trabajador no tenga otra cita a la misma hora")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cita agendada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos, mascota/trabajador inexistente o choque de horario")
    })
    @PostMapping
    public ResponseEntity<Cita> guardar(@Valid @RequestBody CitaRequest request) {
        log.info("POST /api/v1/citas");
        return new ResponseEntity<>(citaService.guardar(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Cambia el estado de una cita (PENDIENTE, CONFIRMADA, CANCELADA, COMPLETADA)")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Cita> cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest request) {
        log.info("PATCH /api/v1/citas/{}/estado", id);
        return ResponseEntity.ok(citaService.cambiarEstado(id, request));
    }

    @Operation(summary = "Cancela una cita (baja logica via estado CANCELADA)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/citas/{}", id);
        citaService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Cita cancelada correctamente"));
    }
}
