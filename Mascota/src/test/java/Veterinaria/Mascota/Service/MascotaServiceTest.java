package Veterinaria.Mascota.Service;

import Veterinaria.Mascota.DTO.MascotaRequest;
import Veterinaria.Mascota.Exception.MascotaNoEncontradaException;
import Veterinaria.Mascota.Model.Mascota;
import Veterinaria.Mascota.Repository.MascotaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Nota: clienteWebClient se inyecta como @Mock sin stubbing. Al no estar
 * configurado, la llamada sobre el lanza NullPointerException, capturada por
 * el patron "fail-open" de MascotaService (catch generico que solo loguea y
 * continua si no es un WebClientResponseException.NotFound), por lo que el
 * test se enfoca en la regla de negocio sin necesitar mockear toda la cadena
 * fluida de WebClient.
 */
@ExtendWith(MockitoExtension.class)
class MascotaServiceTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private WebClient clienteWebClient;

    @InjectMocks
    private MascotaService mascotaService;

    @Test
    @DisplayName("Guardar una mascota valida debe retornar la mascota guardada con activo en true")
    void guardarMascotaValida_debeRetornarMascotaGuardadaYActiva() {
        // Given
        MascotaRequest request = new MascotaRequest("Firulais", "Perro", "Labrador",
                LocalDate.now().minusYears(2), BigDecimal.valueOf(18.5), 1L);

        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(invocacion -> {
            Mascota m = invocacion.getArgument(0);
            m.setId(1L);
            return m;
        });

        // When
        Mascota resultado = mascotaService.guardar(request);

        // Then
        assertNotNull(resultado);
        assertTrue(resultado.getActivo());
        assertEquals("Firulais", resultado.getNombre());
        verify(mascotaRepository, times(1)).save(any(Mascota.class));
    }

    @Test
    @DisplayName("Buscar una mascota por un ID inexistente debe lanzar MascotaNoEncontradaException")
    void buscarPorIdInexistente_debeLanzarExcepcion() {
        // Given
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(MascotaNoEncontradaException.class, () -> mascotaService.buscarPorId(99L));
    }

    @Test
    @DisplayName("Eliminar una mascota existente debe marcarla como inactiva (baja logica)")
    void eliminarMascotaExistente_debeMarcarlaComoInactiva() {
        // Given
        Mascota mascota = new Mascota(1L, "Firulais", "Perro", "Labrador",
                LocalDate.now().minusYears(2), BigDecimal.valueOf(18.5), 1L, true);
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        // When
        mascotaService.eliminar(1L);

        // Then
        assertFalse(mascota.getActivo());
        verify(mascotaRepository, times(1)).save(mascota);
    }
}
