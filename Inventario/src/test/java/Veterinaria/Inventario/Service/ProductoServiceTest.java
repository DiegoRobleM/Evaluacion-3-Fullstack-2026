package Veterinaria.Inventario.Service;

import Veterinaria.Inventario.DTO.AjusteStockRequest;
import Veterinaria.Inventario.Model.Producto;
import Veterinaria.Inventario.Repository.ProductoRepository;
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
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    @DisplayName("Una SALIDA mayor al stock disponible debe lanzar IllegalArgumentException (stock nunca negativo)")
    void ajustarStock_salidaMayorAlStockDisponible_debeLanzarExcepcion() {
        // Given: un producto con solo 5 unidades en stock
        Producto producto = new Producto(1L, "Alimento perro 15kg", "Alimentos", 5, 2,
                BigDecimal.valueOf(35000), true);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        AjusteStockRequest request = new AjusteStockRequest(10, AjusteStockRequest.TipoMovimiento.SALIDA);

        // When / Then: se intenta retirar 10 unidades, mas de las que hay disponibles
        assertThrows(IllegalArgumentException.class, () -> productoService.ajustarStock(1L, request));
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("Una SALIDA dentro del stock disponible debe descontar el stock correctamente")
    void ajustarStock_salidaValida_debeDescontarStock() {
        // Given
        Producto producto = new Producto(1L, "Alimento perro 15kg", "Alimentos", 20, 5,
                BigDecimal.valueOf(35000), true);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        AjusteStockRequest request = new AjusteStockRequest(8, AjusteStockRequest.TipoMovimiento.SALIDA);

        // When
        Producto actualizado = productoService.ajustarStock(1L, request);

        // Then
        assertEquals(12, actualizado.getStockActual());
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    @Test
    @DisplayName("Una ENTRADA debe sumar al stock actual")
    void ajustarStock_entrada_debeSumarStock() {
        // Given
        Producto producto = new Producto(2L, "Shampoo antipulgas", "Higiene", 10, 5,
                BigDecimal.valueOf(8000), true);
        when(productoRepository.findById(2L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        AjusteStockRequest request = new AjusteStockRequest(15, AjusteStockRequest.TipoMovimiento.ENTRADA);

        // When
        Producto actualizado = productoService.ajustarStock(2L, request);

        // Then
        assertEquals(25, actualizado.getStockActual());
    }
}
