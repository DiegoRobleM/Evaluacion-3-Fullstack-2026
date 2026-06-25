package Veterinaria.FichasMedicas.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "fichas_medicas")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FichaMedica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación 1-a-1 con mascota (referencia externa, sin FK física entre microservicios)
    @Column(name = "id_mascota", nullable = false, unique = true)
    private Long idMascota;

    // Última consulta asociada (referencia externa al microservicio Consultas)
    @Column(name = "id_consulta_ultima")
    private Long idConsultaUltima;

    @Column(name = "grupo_sanguineo", length = 10)
    private String grupoSanguineo;

    @Column(name = "alergias", columnDefinition = "TEXT")
    private String alergias;

    @Column(name = "enfermedades_cronicas", columnDefinition = "TEXT")
    private String enfermedadesCronicas;

    @Column(name = "medicamentos_actuales", columnDefinition = "TEXT")
    private String medicamentosActuales;

    @Column(name = "vacunas", columnDefinition = "TEXT")
    private String vacunas;

    @Column(name = "peso_actual", precision = 5, scale = 2)
    private BigDecimal pesoActual;

    @Column(name = "fecha_ultima_actualizacion", nullable = false)
    private LocalDate fechaUltimaActualizacion;

    @Column(name = "observaciones_generales", columnDefinition = "TEXT")
    private String observacionesGenerales;
}
