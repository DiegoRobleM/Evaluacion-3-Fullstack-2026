package Veterinaria.FichasMedicas.DTO;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FichaMedicaRequest {

    @NotNull(message = "El ID de la mascota es obligatorio")
    @Positive(message = "El ID de la mascota debe ser un número positivo")
    private Long idMascota;

    @Positive(message = "El ID de la consulta debe ser un número positivo")
    private Long idConsultaUltima;

    @Size(max = 10, message = "El grupo sanguíneo no puede superar 10 caracteres")
    private String grupoSanguineo;

    private String alergias;

    private String enfermedadesCronicas;

    private String medicamentosActuales;

    private String vacunas;

    @DecimalMin(value = "0.1", message = "El peso debe ser mayor a 0.1 kg")
    @DecimalMax(value = "500.0", message = "El peso no puede superar 500 kg")
    private BigDecimal pesoActual;

    @NotNull(message = "La fecha de última actualización es obligatoria")
    @PastOrPresent(message = "La fecha no puede ser futura")
    private LocalDate fechaUltimaActualizacion;

    private String observacionesGenerales;
}
