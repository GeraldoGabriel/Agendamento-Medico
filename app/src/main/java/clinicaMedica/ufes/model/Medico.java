package clinicaMedica.ufes.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "medico")
public class Medico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idMedico")
    private Integer idMedico;

    @Column(name = "crmMedico", length = 20, nullable = false, unique = true)
    private String crmMedico;

    @Column(name = "nomeMedico", length = 100, nullable = false)
    private String nomeMedico;

    @Column(name = "telefoneMedico", length = 15)
    private String telefoneMedico;

    @Column(name = "emailMedico", length = 100)
    private String emailMedico;

    @ManyToMany
    @JoinTable(
            name = "medico_especialidade",
            joinColumns = @JoinColumn(name = "idMedico"),
            inverseJoinColumns = @JoinColumn(name = "idEspecialidade")
    )
    private List<Especialidade> especialidades = new ArrayList<>();

    public Medico() {}

    public Integer getIdMedico() { return idMedico; }
    public void setIdMedico(Integer idMedico) { this.idMedico = idMedico; }

    public String getCrmMedico() { return crmMedico; }
    public void setCrmMedico(String crmMedico) { this.crmMedico = crmMedico; }

    public String getNomeMedico() { return nomeMedico; }
    public void setNomeMedico(String nomeMedico) { this.nomeMedico = nomeMedico; }

    public String getTelefoneMedico() { return telefoneMedico; }
    public void setTelefoneMedico(String telefoneMedico) { this.telefoneMedico = telefoneMedico; }

    public String getEmailMedico() { return emailMedico; }
    public void setEmailMedico(String emailMedico) { this.emailMedico = emailMedico; }

    public List<Especialidade> getEspecialidades() { return especialidades; }
    public void setEspecialidades(List<Especialidade> especialidades) { this.especialidades = especialidades; }
}