package Veterinaria.Citas.DTO;

import Veterinaria.Citas.Model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CambioEstadoRequest {

    @Schema(example = "CONFIRMADA")
    @NotNull(message = "El nuevo estado es obligatorio")
    private EstadoCita estado;
}
