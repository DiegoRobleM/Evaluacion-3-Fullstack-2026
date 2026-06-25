package Veterinaria.Inventario.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AjusteStockRequest {

    @Schema(example = "10")
    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser un numero positivo")
    private Integer cantidad;

    // ENTRADA: suma stock (ej. reposicion) | SALIDA: resta stock (ej. venta/uso)
    @Schema(example = "SALIDA", allowableValues = {"ENTRADA", "SALIDA"})
    @NotNull(message = "El tipo de movimiento es obligatorio")
    private TipoMovimiento tipoMovimiento;

    public enum TipoMovimiento {
        ENTRADA, SALIDA
    }
}
