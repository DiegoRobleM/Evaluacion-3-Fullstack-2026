package Veterinaria.Citas.Service;

import Veterinaria.Citas.DTO.CitaRequest;
import Veterinaria.Citas.Model.Cita;
import Veterinaria.Citas.Model.EstadoCita;
import Veterinaria.Citas.Repository.CitaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Nota: mascotaWebClient y trabajadorWebClient se inyectan como @Mock sin
 * stubbing. Al no estar configurados, cualquier llamada sobre ellos lanza
 * NullPointerException, la cual es capturada por el patron "fail-open" del
 * Service (catch generico que solo loguea y continua si no es un 404), por
 * lo que el test puede enfocarse unicamente en la regla de negocio de choque
 * de horario sin necesitar mockear toda la cadena fluida de WebClient.
 */
@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private WebClient mascotaWebClient;

    @Mock
    private WebClient trabajadorWebClient;

    @InjectMocks
    private CitaService citaService;

    @Test
    @DisplayName("Agendar una cita cuando el trabajador ya tiene otra a la misma hora debe lanzar IllegalArgumentException")
    void guardarCita_conChoqueDeHorario_debeLanzarExcepcion() {
        // Given
        LocalDateTime fecha = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);
        CitaRequest request = new CitaRequest(1L, 1L, fecha, "Control de vacunas");

        Cita citaExistente = new Cita(5L, 2L, 1L, fecha, "Otra consulta", EstadoCita.PENDIENTE);
        when(citaRepository.findByIdTrabajadorAndFechaHoraAndEstadoNot(1L, fecha, EstadoCita.CANCELADA))
                .thenReturn(List.of(citaExistente));

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> citaService.guardar(request));
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    @DisplayName("Agendar una cita sin choques de horario debe guardarse en estado PENDIENTE")
    void guardarCita_sinChoques_debeGuardarseComoPendiente() {
        // Given
        LocalDateTime fecha = LocalDateTime.now().plusDays(3).withHour(11).withMinute(0).withSecond(0).withNano(0);
        CitaRequest request = new CitaRequest(1L, 1L, fecha, "Consulta general");

        when(citaRepository.findByIdTrabajadorAndFechaHoraAndEstadoNot(1L, fecha, EstadoCita.CANCELADA))
                .thenReturn(List.of());
        when(citaRepository.save(any(Cita.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        // When
        Cita resultado = citaService.guardar(request);

        // Then
        assertEquals(EstadoCita.PENDIENTE, resultado.getEstado());
        verify(citaRepository, times(1)).save(any(Cita.class));
    }
}
