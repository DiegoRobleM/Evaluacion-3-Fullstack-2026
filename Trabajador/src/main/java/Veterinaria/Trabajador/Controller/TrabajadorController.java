package Veterinaria.Trabajador.Controller;

import Veterinaria.Trabajador.DTO.TrabajadorRequest;
import Veterinaria.Trabajador.Model.Trabajador;
import Veterinaria.Trabajador.Service.TrabajadorService;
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
@RequestMapping("/api/v1/trabajadores")
@CrossOrigin(origins = "*")
@Tag(name = "Trabajadores", description = "Personal de la veterinaria: veterinarios, tecnicos y recepcionistas")
public class TrabajadorController {

    private static final Logger log = LoggerFactory.getLogger(TrabajadorController.class);

    @Autowired
    private TrabajadorService trabajadorService;

    @Operation(summary = "Lista los trabajadores activos")
    @GetMapping
    public ResponseEntity<List<Trabajador>> listarTodos() {
        log.info("GET /api/v1/trabajadores");
        return ResponseEntity.ok(trabajadorService.listarTodos());
    }

    @Operation(summary = "Busca un trabajador por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trabajador encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un trabajador con ese ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Trabajador> buscarPorId(@PathVariable Long id) {
        log.info("GET /api/v1/trabajadores/{}", id);
        return ResponseEntity.ok(trabajadorService.buscarPorId(id));
    }

    @Operation(summary = "Lista trabajadores filtrados por cargo")
    @GetMapping("/cargo/{cargo}")
    public ResponseEntity<List<Trabajador>> buscarPorCargo(@PathVariable String cargo) {
        log.info("GET /api/v1/trabajadores/cargo/{}", cargo);
        return ResponseEntity.ok(trabajadorService.buscarPorCargo(cargo));
    }

    @Operation(summary = "Registra un nuevo trabajador", description = "El RUT y el email deben ser unicos")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trabajador creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos, o RUT/email ya registrados")
    })
    @PostMapping
    public ResponseEntity<Trabajador> guardar(@Valid @RequestBody TrabajadorRequest request) {
        log.info("POST /api/v1/trabajadores - Creando trabajador '{}'", request.getNombre());
        return new ResponseEntity<>(trabajadorService.guardar(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualiza los datos de un trabajador")
    @PutMapping("/{id}")
    public ResponseEntity<Trabajador> actualizar(@PathVariable Long id,
                                                  @Valid @RequestBody TrabajadorRequest request) {
        log.info("PUT /api/v1/trabajadores/{}", id);
        return ResponseEntity.ok(trabajadorService.actualizar(id, request));
    }

    @Operation(summary = "Da de baja a un trabajador (baja logica)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/trabajadores/{}", id);
        trabajadorService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Trabajador dado de baja correctamente"));
    }
}
