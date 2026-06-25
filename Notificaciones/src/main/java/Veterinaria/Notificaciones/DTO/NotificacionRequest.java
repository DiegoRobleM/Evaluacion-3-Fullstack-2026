package Veterinaria.Notificaciones.DTO;

import Veterinaria.Notificaciones.Model.TipoNotificacion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificacionRequest {

    @Schema(example = "1")
    @NotNull(message = "El id del cliente es obligatorio")
    private Long idCliente;

    @Schema(example = "Recordatorio de cita")
    @NotBlank(message = "El titulo es obligatorio")
    @Size(min = 3, max = 100, message = "El titulo debe tener entre 3 y 100 caracteres")
    private String titulo;

    @Schema(example = "Su mascota tiene una cita programada para manana a las 10:00")
    @NotBlank(message = "El mensaje es obligatorio")
    @Size(min = 5, max = 500, message = "El mensaje debe tener entre 5 y 500 caracteres")
    private String mensaje;

    @Schema(example = "RECORDATORIO_CITA")
    @NotNull(message = "El tipo de notificacion es obligatorio")
    private TipoNotificacion tipo;
}
