package Veterinaria.Servicios.Service;

import Veterinaria.Servicios.DTO.ServicioRequest;
import Veterinaria.Servicios.Exception.ServicioNoEncontradoException;
import Veterinaria.Servicios.Model.Servicio;
import Veterinaria.Servicios.Repository.ServicioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioServiceTest {

    @Mock
    private ServicioRepository servicioRepository;

    @InjectMocks
    private ServicioService servicioService;

    @Test
    @DisplayName("Guardar un servicio con nombre ya existente debe lanzar IllegalArgumentException")
    void guardarServicioConNombreDuplicado_debeLanzarExcepcion() {
        // Given
        ServicioRequest request = new ServicioRequest("Vacunacion", "Vacuna anual",
                BigDecimal.valueOf(15000), 30);
        when(servicioRepository.existsByNombre("Vacunacion")).thenReturn(true);

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> servicioService.guardar(request));
        verify(servicioRepository, never()).save(any(Servicio.class));
    }

    @Test
    @DisplayName("Guardar un servicio con nombre nuevo debe persistirlo correctamente")
    void guardarServicioValido_debeRetornarServicioGuardado() {
        // Given
        ServicioRequest request = new ServicioRequest("Bano y Peluqueria", "Bano completo",
                BigDecimal.valueOf(20000), 45);
        when(servicioRepository.existsByNombre("Bano y Peluqueria")).thenReturn(false);
        Servicio guardado = new Servicio(1L, "Bano y Peluqueria", "Bano completo",
                BigDecimal.valueOf(20000), 45, true);
        when(servicioRepository.save(any(Servicio.class))).thenReturn(guardado);

        // When
        Servicio resultado = servicioService.guardar(request);

        // Then
        assertNotNull(resultado);
        assertEquals("Bano y Peluqueria", resultado.getNombre());
        assertTrue(resultado.getActivo());
        verify(servicioRepository, times(1)).save(any(Servicio.class));
    }

    @Test
    @DisplayName("Buscar un servicio con id inexistente debe lanzar ServicioNoEncontradoException")
    void buscarPorIdInexistente_debeLanzarExcepcion() {
        // Given
        when(servicioRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ServicioNoEncontradoException.class, () -> servicioService.buscarPorId(99L));
    }
}
