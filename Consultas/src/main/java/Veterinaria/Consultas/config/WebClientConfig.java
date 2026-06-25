package Veterinaria.Consultas.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configura los clientes WebClient usados por Consultas para comunicarse con
 * Mascota y Trabajador. El builder anotado con @LoadBalanced resuelve el
 * nombre logico del servicio (ej. "mascotas") contra Eureka en vez de usar
 * una URL fija (localhost:puerto), por lo que cada bean se "clona" para
 * fijarle su propia baseUrl sin compartir estado mutable entre ellos.
 */
@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }

    @Bean("mascotaWebClient")
    public WebClient mascotaWebClient(WebClient.Builder loadBalancedWebClientBuilder) {
        return loadBalancedWebClientBuilder.clone().baseUrl("http://mascotas").build();
    }

    @Bean("trabajadorWebClient")
    public WebClient trabajadorWebClient(WebClient.Builder loadBalancedWebClientBuilder) {
        return loadBalancedWebClientBuilder.clone().baseUrl("http://trabajadores").build();
    }
}
