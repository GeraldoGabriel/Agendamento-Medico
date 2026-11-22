package clinicaMedica.ufes.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Table(name = "paciente")
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idPaciente")
    private Integer idPaciente;

    @Column(name = "cpfPaciente", length = 11, nullable = false, unique = true)
    private String cpfPaciente;

    @Column(name = "nomePaciente", length = 100, nullable = false)
    private String nomePaciente;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "dtNascimento", nullable = false)
    private LocalDate dtNascimento;

    @Column(name = "sexoPaciente", length = 20)
    private String sexoPaciente;

    @Column(name = "telefonePaciente", length = 15, nullable = false)
    private String telefonePaciente;

    @Column(name = "emailPaciente", length = 100)
    private String emailPaciente;

    @Column(name = "enderecoPaciente", length = 150)
    private String enderecoPaciente;

    public Paciente() {}

    public Integer getIdPaciente() { return idPaciente; }
    public void setIdPaciente(Integer idPaciente) { this.idPaciente = idPaciente; }

    public String getCpfPaciente() { return cpfPaciente; }
    public void setCpfPaciente(String cpfPaciente) { this.cpfPaciente = cpfPaciente; }

    public String getNomePaciente() { return nomePaciente; }
    public void setNomePaciente(String nomePaciente) { this.nomePaciente = nomePaciente; }

    public LocalDate getDtNascimento() { return dtNascimento; }
    public void setDtNascimento(LocalDate dtNascimento) { this.dtNascimento = dtNascimento; }

    public String getSexoPaciente() { return sexoPaciente; }
    public void setSexoPaciente(String sexoPaciente) { this.sexoPaciente = sexoPaciente; }

    public String getTelefonePaciente() { return telefonePaciente; }
    public void setTelefonePaciente(String telefonePaciente) { this.telefonePaciente = telefonePaciente; }

    public String getEmailPaciente() { return emailPaciente; }
    public void setEmailPaciente(String emailPaciente) { this.emailPaciente = emailPaciente; }

    public String getEnderecoPaciente() { return enderecoPaciente; }
    public void setEnderecoPaciente(String enderecoPaciente) { this.enderecoPaciente = enderecoPaciente; }
}