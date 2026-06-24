package Veterinaria.FichasMedicas.Controller;

import Veterinaria.FichasMedicas.DTO.FichaMedicaRequest;
import Veterinaria.FichasMedicas.Model.FichaMedica;
import Veterinaria.FichasMedicas.Service.FichaMedicaService;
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
@RequestMapping("/api/v1/fichas-medicas")
@CrossOrigin(origins = "*")
@Tag(name = "Fichas Medicas", description = "Historial medico de cada mascota: alergias, vacunas, peso y ultima consulta")
public class FichaMedicaController {

    private static final Logger log = LoggerFactory.getLogger(FichaMedicaController.class);

    @Autowired
    private FichaMedicaService fichaMedicaService;

    @Operation(summary = "Lista todas las fichas medicas")
    @GetMapping
    public ResponseEntity<List<FichaMedica>> listarTodas() {
        log.info("GET /api/v1/fichas-medicas");
        return ResponseEntity.ok(fichaMedicaService.listarTodas());
    }

    @Operation(summary = "Busca una ficha medica por su propio ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ficha encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una ficha con ese ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<FichaMedica> buscarPorId(@PathVariable Long id) {
        log.info("GET /api/v1/fichas-medicas/{}", id);
        return ResponseEntity.ok(fichaMedicaService.buscarPorId(id));
    }

    @Operation(summary = "Busca la ficha medica de una mascota especifica", description = "Relacion 1 a 1 entre mascota y ficha")
    @GetMapping("/mascota/{idMascota}")
    public ResponseEntity<FichaMedica> buscarPorMascota(@PathVariable Long idMascota) {
        log.info("GET /api/v1/fichas-medicas/mascota/{}", idMascota);
        return ResponseEntity.ok(fichaMedicaService.buscarPorMascota(idMascota));
    }

    @Operation(summary = "Crea una nueva ficha medica", description = "Verifica que la mascota (y la consulta, si se indica) existan antes de guardar")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ficha creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o ya existe una ficha para esa mascota")
    })
    @PostMapping
    public ResponseEntity<FichaMedica> guardar(@Valid @RequestBody FichaMedicaRequest request) {
        log.info("POST /api/v1/fichas-medicas - mascota id: {}", request.getIdMascota());
        return new ResponseEntity<>(fichaMedicaService.guardar(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualiza una ficha medica existente")
    @PutMapping("/{id}")
    public ResponseEntity<FichaMedica> actualizar(@PathVariable Long id,
                                                   @Valid @RequestBody FichaMedicaRequest request) {
        log.info("PUT /api/v1/fichas-medicas/{}", id);
        return ResponseEntity.ok(fichaMedicaService.actualizar(id, request));
    }

    @Operation(summary = "Elimina una ficha medica de forma definitiva")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/fichas-medicas/{}", id);
        fichaMedicaService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Ficha médica eliminada correctamente"));
    }
}
