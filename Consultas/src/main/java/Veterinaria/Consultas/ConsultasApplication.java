package Veterinaria.Consultas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ConsultasApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConsultasApplication.class, args);
    }
}
