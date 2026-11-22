package clinicaMedica.ufes.repository;

import clinicaMedica.ufes.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PacienteRepository extends JpaRepository<Paciente, Integer> {
    boolean existsByCpfPaciente(String cpfPaciente);
}