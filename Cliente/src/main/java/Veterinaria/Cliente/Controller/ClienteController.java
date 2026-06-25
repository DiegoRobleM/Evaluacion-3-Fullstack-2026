package Veterinaria.Cliente.Controller;

import Veterinaria.Cliente.DTO.ClienteRequest;
import Veterinaria.Cliente.Model.Cliente;
import Veterinaria.Cliente.Service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/api/v1/clientes")
@CrossOrigin(origins = "*")
@Tag(name = "Clientes", description = "Gestion de los duenos de mascotas registrados en la veterinaria")
public class ClienteController {

    private static final Logger log = LoggerFactory.getLogger(ClienteController.class);

    @Autowired
    private ClienteService clienteService;

    @Operation(summary = "Lista todos los clientes registrados")
    @GetMapping
    public ResponseEntity<List<Cliente>> listarTodos() {
        log.info("GET /api/v1/clientes - Listando todos los clientes");
        List<Cliente> clientes = clienteService.listarTodos();
        return ResponseEntity.ok(clientes);
    }

    @Operation(summary = "Busca un cliente por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un cliente con ese ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscarPorId(@Parameter(description = "ID del cliente", example = "1") @PathVariable Long id) {
        log.info("GET /api/v1/clientes/{} - Buscando cliente", id);
        Cliente cliente = clienteService.buscarPorId(id);
        return ResponseEntity.ok(cliente);
    }

    @Operation(summary = "Busca un cliente por su RUT")
    @GetMapping("/rut/{rut}")
    public ResponseEntity<Cliente> buscarPorRut(@PathVariable String rut) {
        log.info("GET /api/v1/clientes/rut/{} - Buscando cliente por RUT", rut);
        Cliente cliente = clienteService.buscarPorRut(rut);
        return ResponseEntity.ok(cliente);
    }

    @Operation(summary = "Registra un nuevo cliente", description = "El RUT y el email deben ser unicos")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos, o RUT/email ya registrados")
    })
    @PostMapping
    public ResponseEntity<Cliente> guardar(@Valid @RequestBody ClienteRequest request) {
        log.info("POST /api/v1/clientes - Creando nuevo cliente con RUT: {}", request.getRut());
        Cliente guardado = clienteService.guardar(request);
        return new ResponseEntity<>(guardado, HttpStatus.CREATED);
    }

    @Operation(summary = "Actualiza los datos de un cliente existente")
    @PutMapping("/{id}")
    public ResponseEntity<Cliente> actualizar(@PathVariable Long id,
                                               @Valid @RequestBody ClienteRequest request) {
        log.info("PUT /api/v1/clientes/{} - Actualizando cliente", id);
        Cliente actualizado = clienteService.actualizar(id, request);
        return ResponseEntity.ok(actualizado);
    }

    @Operation(summary = "Elimina un cliente por ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/clientes/{} - Eliminando cliente", id);
        clienteService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Cliente eliminado correctamente"));
    }
}
