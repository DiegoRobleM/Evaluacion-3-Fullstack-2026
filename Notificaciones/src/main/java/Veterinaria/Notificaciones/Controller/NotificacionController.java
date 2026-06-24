package Veterinaria.Notificaciones.Controller;

import Veterinaria.Notificaciones.DTO.CambioEstadoRequest;
import Veterinaria.Notificaciones.DTO.NotificacionRequest;
import Veterinaria.Notificaciones.Model.Notificacion;
import Veterinaria.Notificaciones.Service.NotificacionService;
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
@RequestMapping("/api/v1/notificaciones")
@CrossOrigin(origins = "*")
@Tag(name = "Notificaciones", description = "Envio de avisos a clientes, con maquina de estados PENDIENTE-ENVIADA-LEIDA/FALLIDA")
public class NotificacionController {

    private static final Logger log = LoggerFactory.getLogger(NotificacionController.class);

    @Autowired
    private NotificacionService notificacionService;

    @Operation(summary = "Lista todas las notificaciones")
    @GetMapping
    public ResponseEntity<List<Notificacion>> listarTodas() {
        log.info("GET /api/v1/notificaciones");
        return ResponseEntity.ok(notificacionService.listarTodas());
    }

    @Operation(summary = "Busca una notificacion por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificacion encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una notificacion con ese ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Notificacion> buscarPorId(@PathVariable Long id) {
        log.info("GET /api/v1/notificaciones/{}", id);
        return ResponseEntity.ok(notificacionService.buscarPorId(id));
    }

    @Operation(summary = "Lista las notificaciones de un cliente")
    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<Notificacion>> listarPorCliente(@PathVariable Long idCliente) {
        log.info("GET /api/v1/notificaciones/cliente/{}", idCliente);
        return ResponseEntity.ok(notificacionService.listarPorCliente(idCliente));
    }

    @Operation(summary = "Crea una nueva notificacion (queda en estado PENDIENTE)")
    @PostMapping
    public ResponseEntity<Notificacion> guardar(@Valid @RequestBody NotificacionRequest request) {
        log.info("POST /api/v1/notificaciones");
        return new ResponseEntity<>(notificacionService.guardar(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Cambia el estado de una notificacion",
            description = "Respeta la maquina de estados: PENDIENTE->ENVIADA->LEIDA, con FALLIDA como salida alternativa")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "400", description = "Transicion de estado invalida")
    })
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Notificacion> cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest request) {
        log.info("PATCH /api/v1/notificaciones/{}/estado", id);
        return ResponseEntity.ok(notificacionService.cambiarEstado(id, request));
    }
}
