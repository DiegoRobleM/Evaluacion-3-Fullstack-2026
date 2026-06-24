package Veterinaria.EurekaServer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test de contexto: verifica que el modulo Eureka Server levante el
 * contexto de Spring correctamente (sin errores de configuracion).
 */
@SpringBootTest
class EurekaServerApplicationTests {

    @Test
    @DisplayName("El contexto de Spring del servidor Eureka debe cargar sin errores")
    void contextLoads() {
        // Si el contexto no logra inicializar, este test falla automaticamente
    }
}
