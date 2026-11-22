package clinicaMedica.ufes.repository;

import clinicaMedica.ufes.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicoRepository extends JpaRepository<Medico, Integer> {
    boolean existsByCrmMedico(String crmMedico);
}