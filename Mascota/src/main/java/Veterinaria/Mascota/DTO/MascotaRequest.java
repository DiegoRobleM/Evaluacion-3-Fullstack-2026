package Veterinaria.Mascota.DTO;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MascotaRequest {

    @NotBlank(message = "El nombre de la mascota es obligatorio")
    @Size(min = 1, max = 100, message = "El nombre debe tener entre 1 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "La especie es obligatoria")
    @Pattern(regexp = "^(Perro|Gato|Ave|Conejo|Hamster|Reptil|Otro)$",
             message = "Especie inválida. Valores permitidos: Perro, Gato, Ave, Conejo, Hamster, Reptil, Otro")
    private String especie;

    @NotBlank(message = "La raza es obligatoria")
    @Size(min = 2, max = 100, message = "La raza debe tener entre 2 y 100 caracteres")
    private String raza;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser una fecha pasada")
    private LocalDate fechaNacimiento;

    @NotNull(message = "El peso es obligatorio")
    @DecimalMin(value = "0.1", message = "El peso debe ser mayor a 0.1 kg")
    @DecimalMax(value = "500.0", message = "El peso no puede superar 500 kg")
    private BigDecimal peso;

    @NotNull(message = "El ID del cliente es obligatorio")
    @Positive(message = "El ID del cliente debe ser un número positivo")
    private Long idCliente;
}
