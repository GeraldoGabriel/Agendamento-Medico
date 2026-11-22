package clinicaMedica.ufes.repository;

import clinicaMedica.ufes.model.Especialidade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EspecialidadeRepository extends JpaRepository<Especialidade, Integer> {
    boolean existsByNomeEspecialidade(String nomeEspecialidade);
}