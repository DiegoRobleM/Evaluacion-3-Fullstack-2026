package Veterinaria.Consultas.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "consultas")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Referencia a la mascota en el microservicio Mascota
    @Column(name = "id_mascota", nullable = false)
    private Long idMascota;

    // Referencia al trabajador en el microservicio Trabajador
    @Column(name = "id_trabajador", nullable = false)
    private Long idTrabajador;

    @Column(name = "fecha_consulta", nullable = false)
    private LocalDate fechaConsulta;

    @Column(name = "hora_consulta", nullable = false)
    private LocalTime horaConsulta;

    @Column(name = "motivo", nullable = false, length = 200)
    private String motivo;

    @Column(name = "diagnostico", length = 500)
    private String diagnostico;

    @Column(name = "tratamiento", length = 500)
    private String tratamiento;

    // Estado: PENDIENTE, EN_CURSO, COMPLETADA, CANCELADA
    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "observaciones", length = 500)
    private String observaciones;
}
