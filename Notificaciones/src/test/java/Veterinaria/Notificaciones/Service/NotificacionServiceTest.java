package Veterinaria.Notificaciones.Service;

import Veterinaria.Notificaciones.DTO.CambioEstadoRequest;
import Veterinaria.Notificaciones.Model.EstadoNotificacion;
import Veterinaria.Notificaciones.Model.Notificacion;
import Veterinaria.Notificaciones.Model.TipoNotificacion;
import Veterinaria.Notificaciones.Repository.NotificacionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacionServiceTest {

    @Mock
    private NotificacionRepository notificacionRepository;

    @Mock
    private WebClient clienteWebClient;

    @InjectMocks
    private NotificacionService notificacionService;

    @Test
    @DisplayName("Intentar pasar de LEIDA a ENVIADA (estado final) debe lanzar IllegalArgumentException")
    void cambiarEstado_transicionInvalidaDesdeEstadoFinal_debeLanzarExcepcion() {
        // Given: una notificacion que ya fue leida (estado final, sin salidas validas)
        Notificacion notificacion = new Notificacion(1L, 1L, "Recordatorio", "Su mascota tiene hora",
                TipoNotificacion.RECORDATORIO_CITA, EstadoNotificacion.LEIDA,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().minusHours(2));
        when(notificacionRepository.findById(1L)).thenReturn(Optional.of(notificacion));

        CambioEstadoRequest request = new CambioEstadoRequest(EstadoNotificacion.ENVIADA);

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> notificacionService.cambiarEstado(1L, request));
        verify(notificacionRepository, never()).save(any(Notificacion.class));
    }

    @Test
    @DisplayName("Pasar de PENDIENTE a ENVIADA debe ser una transicion valida y registrar la fecha de envio")
    void cambiarEstado_transicionValida_debeActualizarEstadoYFechaEnvio() {
        // Given
        Notificacion notificacion = new Notificacion(2L, 1L, "Promocion", "20% de descuento en vacunas",
                TipoNotificacion.PROMOCION, EstadoNotificacion.PENDIENTE,
                LocalDateTime.now(), null);
        when(notificacionRepository.findById(2L)).thenReturn(Optional.of(notificacion));
        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        CambioEstadoRequest request = new CambioEstadoRequest(EstadoNotificacion.ENVIADA);

        // When
        Notificacion resultado = notificacionService.cambiarEstado(2L, request);

        // Then
        assertEquals(EstadoNotificacion.ENVIADA, resultado.getEstado());
        assertNotNull(resultado.getFechaEnvio());
    }
}
