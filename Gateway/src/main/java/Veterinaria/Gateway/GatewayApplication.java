package Veterinaria.Gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Punto unico de entrada al sistema. Todas las peticiones externas pasan por
 * aqui (puerto 8090) y se redirigen al microservicio correspondiente segun
 * la ruta, resolviendo el nombre del servicio contra Eureka (lb://).
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
