package clinicaMedica.ufes.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalTime;

@Entity
@Table(name = "disponibilidade_medica")
public class DisponibilidadeMedica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idDisponibilidade")
    private Integer idDisponibilidade;

    @Column(name = "diaSemana", length = 15, nullable = false)
    private String diaSemana;

    @DateTimeFormat(pattern = "HH:mm")
    @Column(name = "horaInicio", nullable = false)
    private LocalTime horaInicio;

    @DateTimeFormat(pattern = "HH:mm")
    @Column(name = "horaFim", nullable = false)
    private LocalTime horaFim;

    @ManyToOne
    @JoinColumn(name = "idMedico", nullable = false)
    private Medico medico;

    public DisponibilidadeMedica() {}

    public Integer getIdDisponibilidade() { return idDisponibilidade; }
    public void setIdDisponibilidade(Integer idDisponibilidade) { this.idDisponibilidade = idDisponibilidade; }

    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFim() { return horaFim; }
    public void setHoraFim(LocalTime horaFim) { this.horaFim = horaFim; }

    public Medico getMedico() { return medico; }
    public void setMedico(Medico medico) { this.medico = medico; }
}