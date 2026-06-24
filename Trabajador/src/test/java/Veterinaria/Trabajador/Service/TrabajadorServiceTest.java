package Veterinaria.Trabajador.Service;

import Veterinaria.Trabajador.DTO.TrabajadorRequest;
import Veterinaria.Trabajador.Exception.TrabajadorNoEncontradoException;
import Veterinaria.Trabajador.Model.Trabajador;
import Veterinaria.Trabajador.Repository.TrabajadorRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrabajadorServiceTest {

    @Mock
    private TrabajadorRepository trabajadorRepository;

    @InjectMocks
    private TrabajadorService trabajadorService;

    @Test
    @DisplayName("Guardar un trabajador con RUT ya registrado debe lanzar IllegalArgumentException")
    void guardarTrabajadorConRutDuplicado_debeLanzarExcepcion() {
        // Given
        TrabajadorRequest request = new TrabajadorRequest("Pedro Diaz", "15234567-8", "Veterinario",
                "Cirugia", "+56911112222", "pedro.diaz@vet.cl", LocalDate.now());
        when(trabajadorRepository.existsByRut("15234567-8")).thenReturn(true);

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> trabajadorService.guardar(request));
        verify(trabajadorRepository, never()).save(any(Trabajador.class));
    }

    @Test
    @DisplayName("Guardar un trabajador con datos validos debe persistirlo activo")
    void guardarTrabajadorValido_debeRetornarTrabajadorGuardado() {
        // Given
        TrabajadorRequest request = new TrabajadorRequest("Laura Vidal", "21333444-5", "Recepcionista",
                null, "+56933334444", "laura.vidal@vet.cl", LocalDate.now());
        when(trabajadorRepository.existsByRut("21333444-5")).thenReturn(false);
        when(trabajadorRepository.existsByEmail("laura.vidal@vet.cl")).thenReturn(false);

        Trabajador guardado = new Trabajador(1L, "Laura Vidal", "21333444-5", "Recepcionista",
                null, "+56933334444", "laura.vidal@vet.cl", LocalDate.now(), true);
        when(trabajadorRepository.save(any(Trabajador.class))).thenReturn(guardado);

        // When
        Trabajador resultado = trabajadorService.guardar(request);

        // Then
        assertNotNull(resultado);
        assertTrue(resultado.getActivo());
        assertEquals("Recepcionista", resultado.getCargo());
        verify(trabajadorRepository, times(1)).save(any(Trabajador.class));
    }

    @Test
    @DisplayName("Buscar un trabajador con id inexistente debe lanzar TrabajadorNoEncontradoException")
    void buscarPorIdInexistente_debeLanzarExcepcion() {
        // Given
        when(trabajadorRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(TrabajadorNoEncontradoException.class, () -> trabajadorService.buscarPorId(99L));
    }
}
