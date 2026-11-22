package clinicaMedica.ufes.model;

import jakarta.persistence.*;

@Entity
@Table(name = "especialidade")
public class Especialidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEspecialidade")
    private Integer idEspecialidade;

    @Column(name = "nomeEspecialidade", length = 60, nullable = false, unique = true)
    private String nomeEspecialidade;

    @Column(name = "descricaoEspecialidade", length = 255)
    private String descricaoEspecialidade;

    public Especialidade() {}

    public Integer getIdEspecialidade() { return idEspecialidade; }
    public void setIdEspecialidade(Integer idEspecialidade) { this.idEspecialidade = idEspecialidade; }

    public String getNomeEspecialidade() { return nomeEspecialidade; }
    public void setNomeEspecialidade(String nomeEspecialidade) { this.nomeEspecialidade = nomeEspecialidade; }

    public String getDescricaoEspecialidade() { return descricaoEspecialidade; }
    public void setDescricaoEspecialidade(String descricaoEspecialidade) { this.descricaoEspecialidade = descricaoEspecialidade; }
}