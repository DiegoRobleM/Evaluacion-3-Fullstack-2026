package Veterinaria.Consultas.Controller;

import Veterinaria.Consultas.DTO.ConsultaRequest;
import Veterinaria.Consultas.Model.Consulta;
import Veterinaria.Consultas.Service.ConsultaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/consultas")
@CrossOrigin(origins = "*")
@Tag(name = "Consultas", description = "Consultas medicas que relacionan una mascota con el trabajador que la atiende")
public class ConsultaController {

    private static final Logger log = LoggerFactory.getLogger(ConsultaController.class);

    @Autowired
    private ConsultaService consultaService;

    @Operation(summary = "Lista todas las consultas")
    @GetMapping
    public ResponseEntity<List<Consulta>> listarTodas() {
        log.info("GET /api/v1/consultas");
        return ResponseEntity.ok(consultaService.listarTodas());
    }

    @Operation(summary = "Busca una consulta por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una consulta con ese ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Consulta> buscarPorId(@PathVariable Long id) {
        log.info("GET /api/v1/consultas/{}", id);
        return ResponseEntity.ok(consultaService.buscarPorId(id));
    }

    @Operation(summary = "Lista las consultas de una mascota")
    @GetMapping("/mascota/{idMascota}")
    public ResponseEntity<List<Consulta>> listarPorMascota(@PathVariable Long idMascota) {
        log.info("GET /api/v1/consultas/mascota/{}", idMascota);
        return ResponseEntity.ok(consultaService.listarPorMascota(idMascota));
    }

    @Operation(summary = "Lista las consultas atendidas por un trabajador")
    @GetMapping("/trabajador/{idTrabajador}")
    public ResponseEntity<List<Consulta>> listarPorTrabajador(@PathVariable Long idTrabajador) {
        log.info("GET /api/v1/consultas/trabajador/{}", idTrabajador);
        return ResponseEntity.ok(consultaService.listarPorTrabajador(idTrabajador));
    }

    @Operation(summary = "Lista las consultas por estado", description = "Valores permitidos: PENDIENTE, EN_CURSO, COMPLETADA, CANCELADA")
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<Consulta>> listarPorEstado(@PathVariable String estado) {
        log.info("GET /api/v1/consultas/estado/{}", estado);
        return ResponseEntity.ok(consultaService.listarPorEstado(estado));
    }

    @Operation(summary = "Lista las consultas agendadas en una fecha especifica")
    @GetMapping("/fecha")
    public ResponseEntity<List<Consulta>> listarPorFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        log.info("GET /api/v1/consultas/fecha?fecha={}", fecha);
        return ResponseEntity.ok(consultaService.listarPorFecha(fecha));
    }

    @Operation(summary = "Registra una nueva consulta", description = "Verifica que la mascota y el trabajador existan antes de guardar")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Consulta creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos, mascota o trabajador inexistente")
    })
    @PostMapping
    public ResponseEntity<Consulta> guardar(@Valid @RequestBody ConsultaRequest request) {
        log.info("POST /api/v1/consultas - mascota: {}, trabajador: {}",
                request.getIdMascota(), request.getIdTrabajador());
        return new ResponseEntity<>(consultaService.guardar(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualiza una consulta existente")
    @PutMapping("/{id}")
    public ResponseEntity<Consulta> actualizar(@PathVariable Long id,
                                                @Valid @RequestBody ConsultaRequest request) {
        log.info("PUT /api/v1/consultas/{}", id);
        return ResponseEntity.ok(consultaService.actualizar(id, request));
    }

    @Operation(summary = "Elimina una consulta de forma definitiva")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/consultas/{}", id);
        consultaService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Consulta eliminada correctamente"));
    }
}
