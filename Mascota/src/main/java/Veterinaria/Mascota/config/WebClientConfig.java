package Veterinaria.Mascota.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configura el WebClient que usa Mascota para comunicarse con Cliente. El
 * builder anotado con @LoadBalanced resuelve el nombre logico del servicio
 * ("clientes", igual al spring.application.name del microservicio Cliente)
 * contra Eureka, en vez de depender de una URL fija como localhost:8080.
 */
@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public WebClient clienteWebClient(WebClient.Builder loadBalancedWebClientBuilder) {
        return loadBalancedWebClientBuilder.clone().baseUrl("http://clientes").build();
    }
}
