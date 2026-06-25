package Veterinaria.Consultas.Service;

import Veterinaria.Consultas.DTO.ConsultaRequest;
import Veterinaria.Consultas.Exception.ConsultaNoEncontradaException;
import Veterinaria.Consultas.Model.Consulta;
import Veterinaria.Consultas.Repository.ConsultaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Nota: mascotaWebClient y trabajadorWebClient se inyectan como @Mock sin
 * stubbing. Al no estar configurados, cualquier llamada sobre ellos lanza
 * NullPointerException, capturada por el patron "fail-open" del Service
 * (catch generico que solo loguea y continua si no es un 404), por lo que el
 * test puede enfocarse en la regla de negocio sin mockear toda la cadena
 * fluida de WebClient.
 */
@ExtendWith(MockitoExtension.class)
class ConsultaServiceTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @Mock
    private WebClient mascotaWebClient;

    @Mock
    private WebClient trabajadorWebClient;

    @InjectMocks
    private ConsultaService consultaService;

    @Test
    @DisplayName("Guardar una consulta sin estado especificado debe asignar PENDIENTE por defecto")
    void guardarConsultaSinEstado_debeAsignarPendientePorDefecto() {
        // Given
        ConsultaRequest request = new ConsultaRequest(1L, 1L, LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), "Control de rutina", null, null, null, null);

        when(consultaRepository.save(any(Consulta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        // When
        Consulta resultado = consultaService.guardar(request);

        // Then
        assertEquals("PENDIENTE", resultado.getEstado());
        verify(consultaRepository, times(1)).save(any(Consulta.class));
    }

    @Test
    @DisplayName("Buscar una consulta por un ID inexistente debe lanzar ConsultaNoEncontradaException")
    void buscarPorIdInexistente_debeLanzarExcepcion() {
        // Given
        when(consultaRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ConsultaNoEncontradaException.class, () -> consultaService.buscarPorId(99L));
    }

    @Test
    @DisplayName("Eliminar una consulta inexistente debe lanzar ConsultaNoEncontradaException sin llamar a deleteById")
    void eliminarConsultaInexistente_debeLanzarExcepcion() {
        // Given
        when(consultaRepository.existsById(99L)).thenReturn(false);

        // When / Then
        assertThrows(ConsultaNoEncontradaException.class, () -> consultaService.eliminar(99L));
        verify(consultaRepository, never()).deleteById(any());
    }
}
