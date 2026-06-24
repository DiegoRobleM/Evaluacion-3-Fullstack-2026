package Veterinaria.Consultas.DTO;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConsultaRequest {

    @NotNull(message = "El ID de la mascota es obligatorio")
    @Positive(message = "El ID de la mascota debe ser un número positivo")
    private Long idMascota;

    @NotNull(message = "El ID del trabajador es obligatorio")
    @Positive(message = "El ID del trabajador debe ser un número positivo")
    private Long idTrabajador;

    @NotNull(message = "La fecha de la consulta es obligatoria")
    private LocalDate fechaConsulta;

    @NotNull(message = "La hora de la consulta es obligatoria")
    private LocalTime horaConsulta;

    @NotBlank(message = "El motivo de la consulta es obligatorio")
    @Size(min = 5, max = 200, message = "El motivo debe tener entre 5 y 200 caracteres")
    private String motivo;

    @Size(max = 500, message = "El diagnóstico no puede superar 500 caracteres")
    private String diagnostico;

    @Size(max = 500, message = "El tratamiento no puede superar 500 caracteres")
    private String tratamiento;

    // Estado es opcional al crear — si no se envía, el servicio asigna PENDIENTE por defecto
    @Pattern(regexp = "^(PENDIENTE|EN_CURSO|COMPLETADA|CANCELADA)$",
             message = "Estado inválido. Valores permitidos: PENDIENTE, EN_CURSO, COMPLETADA, CANCELADA")
    private String estado;

    @Size(max = 500, message = "Las observaciones no pueden superar 500 caracteres")
    private String observaciones;
}
