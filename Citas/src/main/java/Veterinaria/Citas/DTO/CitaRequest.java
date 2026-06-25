package Veterinaria.Citas.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CitaRequest {

    @Schema(example = "1")
    @NotNull(message = "El id de la mascota es obligatorio")
    private Long idMascota;

    @Schema(example = "1")
    @NotNull(message = "El id del trabajador es obligatorio")
    private Long idTrabajador;

    @Schema(example = "2026-07-15T10:30:00")
    @NotNull(message = "La fecha y hora son obligatorias")
    @Future(message = "La fecha de la cita debe ser futura")
    private LocalDateTime fechaHora;

    @Schema(example = "Control de vacunas")
    @NotBlank(message = "El motivo es obligatorio")
    @Size(min = 3, max = 200, message = "El motivo debe tener entre 3 y 200 caracteres")
    private String motivo;
}
