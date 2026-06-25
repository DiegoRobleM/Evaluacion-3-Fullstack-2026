package Veterinaria.Servicios.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServicioRequest {

    @Schema(example = "Vacunacion antirrabica")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String nombre;

    @Schema(example = "Aplicacion de vacuna antirrabica anual para perros y gatos")
    @NotBlank(message = "La descripcion es obligatoria")
    @Size(min = 5, max = 300, message = "La descripcion debe tener entre 5 y 300 caracteres")
    private String descripcion;

    @Schema(example = "15000")
    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser un numero positivo")
    private BigDecimal precio;

    @Schema(example = "30")
    @NotNull(message = "La duracion estimada es obligatoria")
    @Positive(message = "La duracion debe ser un numero positivo de minutos")
    @Max(value = 480, message = "La duracion no puede superar 480 minutos (8 horas)")
    private Integer duracionMinutos;
}
