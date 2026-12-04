
package clinicaMedica.ufes.repository;

import clinicaMedica.ufes.model.DisponibilidadeMedica;
import java.time.LocalTime;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisponibilidadeMedicaRepository
    extends JpaRepository<DisponibilidadeMedica, Integer> {

  boolean existsByMedico_IdMedicoAndDiaSemanaAndHoraInicioLessThanAndHoraFimGreaterThan(
      Integer idMedico,
      String diaSemana,
      LocalTime horaFim,
      LocalTime horaInicio
  );
}

