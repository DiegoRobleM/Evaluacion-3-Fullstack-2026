package Veterinaria.Cliente.Service;

import Veterinaria.Cliente.DTO.ClienteRequest;
import Veterinaria.Cliente.Exception.ClienteNoEncontradoException;
import Veterinaria.Cliente.Model.Cliente;
import Veterinaria.Cliente.Repository.ClienteRepository;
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
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    @DisplayName("Guardar un cliente con RUT ya registrado debe lanzar IllegalArgumentException")
    void guardarClienteConRutDuplicado_debeLanzarExcepcion() {
        // Given
        ClienteRequest request = new ClienteRequest("Juan Soto", "12345678-9", "+56912345678",
                "juan.soto@email.com", "Calle Falsa 123, Santiago", LocalDate.now());
        when(clienteRepository.existsByRut("12345678-9")).thenReturn(true);

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> clienteService.guardar(request));
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Guardar un cliente con RUT y email nuevos debe persistirlo correctamente")
    void guardarClienteValido_debeRetornarClienteGuardado() {
        // Given
        ClienteRequest request = new ClienteRequest("Camila Rojas", "20111222-3", "+56922334455",
                "camila.rojas@email.com", "Av. Siempre Viva 742, Providencia", LocalDate.now());
        when(clienteRepository.existsByRut("20111222-3")).thenReturn(false);
        when(clienteRepository.existsByEmail("camila.rojas@email.com")).thenReturn(false);

        Cliente guardado = new Cliente(1L, "Camila Rojas", "20111222-3", "+56922334455",
                "camila.rojas@email.com", "Av. Siempre Viva 742, Providencia", LocalDate.now());
        when(clienteRepository.save(any(Cliente.class))).thenReturn(guardado);

        // When
        Cliente resultado = clienteService.guardar(request);

        // Then
        assertNotNull(resultado);
        assertEquals("Camila Rojas", resultado.getNombre());
        assertEquals("20111222-3", resultado.getRut());
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Buscar un cliente con id inexistente debe lanzar ClienteNoEncontradoException")
    void buscarPorIdInexistente_debeLanzarExcepcion() {
        // Given
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ClienteNoEncontradoException.class, () -> clienteService.buscarPorId(99L));
    }
}
