package Veterinaria.FichasMedicas.Service;

import Veterinaria.FichasMedicas.DTO.FichaMedicaRequest;
import Veterinaria.FichasMedicas.Exception.FichaMedicaNoEncontradaException;
import Veterinaria.FichasMedicas.Model.FichaMedica;
import Veterinaria.FichasMedicas.Repository.FichaMedicaRepository;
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
 * Nota: mascotaWebClient y consultaWebClient se inyectan como @Mock sin
 * stubbing. Al no estar configurados, cualquier llamada sobre ellos lanza
 * NullPointerException, capturada por el patron "fail-open" del Service
 * (catch generico que solo loguea y continua si no es un 404), por lo que el
 * test puede enfocarse en la regla de negocio sin mockear toda la cadena
 * fluida de WebClient.
 */
@ExtendWith(MockitoExtension.class)
class FichaMedicaServiceTest {

    @Mock
    private FichaMedicaRepository fichaMedicaRepository;

    @Mock
    private WebClient mascotaWebClient;

    @Mock
    private WebClient consultaWebClient;

    @InjectMocks
    private FichaMedicaService fichaMedicaService;

    @Test
    @DisplayName("Crear una ficha para una mascota que ya tiene ficha debe lanzar IllegalArgumentException")
    void guardarFicha_mascotaConFichaExistente_debeLanzarExcepcion() {
        // Given
        FichaMedicaRequest request = new FichaMedicaRequest(1L, null, "A", "Ninguna",
                "Ninguna", "Ninguno", "Antirrabica", BigDecimal.valueOf(12.5), LocalDate.now(), "Sin novedad");
        when(fichaMedicaRepository.existsByIdMascota(1L)).thenReturn(true);

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> fichaMedicaService.guardar(request));
        verify(fichaMedicaRepository, never()).save(any(FichaMedica.class));
    }

    @Test
    @DisplayName("Crear una ficha para una mascota sin ficha previa debe guardarse correctamente")
    void guardarFicha_mascotaSinFichaPrevia_debeGuardarseCorrectamente() {
        // Given
        FichaMedicaRequest request = new FichaMedicaRequest(6L, null, "A", "Ninguna",
                "Ninguna", "Ninguno", "Antirrabica", BigDecimal.valueOf(10.0), LocalDate.now(), "Sin novedad");
        when(fichaMedicaRepository.existsByIdMascota(6L)).thenReturn(false);
        when(fichaMedicaRepository.save(any(FichaMedica.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        // When
        FichaMedica resultado = fichaMedicaService.guardar(request);

        // Then
        assertEquals(6L, resultado.getIdMascota());
        verify(fichaMedicaRepository, times(1)).save(any(FichaMedica.class));
    }

    @Test
    @DisplayName("Buscar la ficha de una mascota sin ficha registrada debe lanzar FichaMedicaNoEncontradaException")
    void buscarPorMascotaSinFicha_debeLanzarExcepcion() {
        // Given
        when(fichaMedicaRepository.findByIdMascota(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(FichaMedicaNoEncontradaException.class, () -> fichaMedicaService.buscarPorMascota(99L));
    }
}
