package Veterinaria.Facturacion.Service;

import Veterinaria.Facturacion.DTO.FacturaRequest;
import Veterinaria.Facturacion.Exception.FacturaNoEncontradaException;
import Veterinaria.Facturacion.Model.Factura;
import Veterinaria.Facturacion.Repository.FacturaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Los WebClient se inyectan como @Mock sin stubbing: la verificacion de
 * consulta duplicada ocurre ANTES de cualquier llamada WebClient en
 * FacturaService.guardar(), por lo que el test de duplicado nunca llega a
 * necesitar esas llamadas.
 */
@ExtendWith(MockitoExtension.class)
class FacturaServiceTest {

    @Mock
    private FacturaRepository facturaRepository;

    @Mock
    private WebClient clienteWebClient;

    @Mock
    private WebClient consultaWebClient;

    @Mock
    private WebClient servicioWebClient;

    @InjectMocks
    private FacturaService facturaService;

    @Test
    @DisplayName("Emitir una factura para una consulta ya facturada debe lanzar IllegalArgumentException")
    void guardarFactura_consultaYaFacturada_debeLanzarExcepcion() {
        // Given
        FacturaRequest request = new FacturaRequest(1L, 10L, 1L, "Efectivo");
        when(facturaRepository.existsByIdConsulta(10L)).thenReturn(true);

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> facturaService.guardar(request));
        verify(facturaRepository, never()).save(any(Factura.class));
    }

    @Test
    @DisplayName("Buscar una factura con id inexistente debe lanzar FacturaNoEncontradaException")
    void buscarPorIdInexistente_debeLanzarExcepcion() {
        // Given
        when(facturaRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(FacturaNoEncontradaException.class, () -> facturaService.buscarPorId(99L));
    }
}
