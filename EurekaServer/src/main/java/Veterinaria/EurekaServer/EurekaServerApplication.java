package Veterinaria.EurekaServer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Servidor de Service Discovery. Los 10 microservicios y el Gateway se
 * registran aqui al iniciar (gracias a la dependencia eureka-client y la
 * propiedad eureka.client.service-url.defaultZone en cada application.yml).
 * Panel web disponible en http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
