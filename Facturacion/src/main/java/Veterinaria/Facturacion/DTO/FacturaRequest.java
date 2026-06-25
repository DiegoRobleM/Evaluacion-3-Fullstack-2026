package Veterinaria.Facturacion.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FacturaRequest {

    @Schema(example = "1")
    @NotNull(message = "El id del cliente es obligatorio")
    private Long idCliente;

    @Schema(example = "1")
    @NotNull(message = "El id de la consulta es obligatorio")
    private Long idConsulta;

    @Schema(example = "1")
    @NotNull(message = "El id del servicio facturado es obligatorio")
    private Long idServicio;

    @Schema(example = "Efectivo", allowableValues = {"Efectivo", "Debito", "Credito", "Transferencia"})
    @NotBlank(message = "El metodo de pago es obligatorio")
    private String metodoPago;
}
