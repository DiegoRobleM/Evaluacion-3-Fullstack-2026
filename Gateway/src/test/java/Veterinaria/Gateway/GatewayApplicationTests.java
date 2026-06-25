package Veterinaria.Gateway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Test de contexto: verifica que el Gateway levante el contexto de Spring y
 * cargue correctamente la configuracion de rutas definida en application.yml.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayApplicationTests {

    @Test
    @DisplayName("El contexto de Spring del Gateway debe cargar sin errores junto con sus rutas")
    void contextLoads() {
        // Si alguna ruta o configuracion de Spring Cloud Gateway es invalida,
        // el contexto no levanta y este test falla automaticamente
    }
}
