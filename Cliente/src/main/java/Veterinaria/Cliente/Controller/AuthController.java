package Veterinaria.Cliente.Controller;

import Veterinaria.Cliente.DTO.LoginRequest;
import Veterinaria.Cliente.DTO.LoginResponse;
import Veterinaria.Cliente.Service.AuthService;
import Veterinaria.Cliente.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
@Tag(name = "Autenticacion", description = "Login y generacion de tokens JWT para acceder a las rutas protegidas")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @Operation(summary = "Inicia sesion y obtiene un token JWT", description = "Credenciales de demostracion: usuario 'admin', clave '1234'")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login exitoso, retorna el token Bearer"),
            @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        log.info("Solicitud de login recibida para usuario: {}", request.getUsername());

        if (!authService.validarCredenciales(request.getUsername(), request.getPassword())) {
            log.warn("Login fallido para usuario: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", "Credenciales incorrectas"));
        }

        String token = jwtService.generateToken(request.getUsername());
        log.info("Token generado exitosamente para usuario: {}", request.getUsername());
        return ResponseEntity.ok(new LoginResponse(token, "Bearer"));
    }
}
