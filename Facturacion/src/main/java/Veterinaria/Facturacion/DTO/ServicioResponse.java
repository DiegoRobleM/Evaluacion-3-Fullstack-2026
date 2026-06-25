package Veterinaria.Facturacion.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// Representa la respuesta JSON del microservicio Servicios (solo los campos que necesitamos)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServicioResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer duracionMinutos;
    private Boolean activo;
}
