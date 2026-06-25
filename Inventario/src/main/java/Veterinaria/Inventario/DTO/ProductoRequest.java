package Veterinaria.Inventario.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductoRequest {

    @Schema(example = "Alimento para perro adulto 15kg")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String nombre;

    @Schema(example = "Alimentos")
    @NotBlank(message = "La categoria es obligatoria")
    @Size(max = 50, message = "La categoria no puede superar 50 caracteres")
    private String categoria;

    @Schema(example = "20")
    @NotNull(message = "El stock actual es obligatorio")
    @PositiveOrZero(message = "El stock actual no puede ser negativo")
    private Integer stockActual;

    @Schema(example = "5")
    @NotNull(message = "El stock minimo es obligatorio")
    @PositiveOrZero(message = "El stock minimo no puede ser negativo")
    private Integer stockMinimo;

    @Schema(example = "35000")
    @NotNull(message = "El precio unitario es obligatorio")
    @Positive(message = "El precio unitario debe ser un numero positivo")
    private BigDecimal precioUnitario;
}
