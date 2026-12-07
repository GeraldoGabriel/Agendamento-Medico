package clinicaMedica.ufes.service;

import clinicaMedica.ufes.repository.MedicoRepository;

import java.util.stream.Stream;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedicoService {

  private final MedicoRepository medicoRepo;
  private final JdbcTemplate jdbc;

  public MedicoService(
      MedicoRepository medicoRepo,
      JdbcTemplate jdbc
  ) {
    this.medicoRepo = medicoRepo;
    this.jdbc = jdbc;
  }

  @Transactional
  public void excluir(Integer id) {

    bloquearAgenda(id, id);

    Long consultas = jdbc.queryForObject(
        "SELECT COUNT(*) FROM CONSULTA WHERE idMedico = ?",
        Long.class,
        id
    );

    if (consultas != null && consultas > 0) {
      throw new IllegalArgumentException(
          "O médico possui consultas registradas.");
    }

    Long disponibilidades = jdbc.queryForObject(
        "SELECT COUNT(*) FROM DISPONIBILIDADE_MEDICA WHERE idMedico = ?",
        Long.class,
        id
    );

    if (disponibilidades != null && disponibilidades > 0) {
      throw new IllegalArgumentException(
          "Remova as disponibilidades do médico antes da exclusão.");
    }

    medicoRepo.deleteById(id);
    medicoRepo.flush();
  }
  // As operações de agenda chamam este método dentro da transação.
  void bloquearAgenda(Integer idAtual, Integer idNovo) {
    Stream.of(idAtual, idNovo).distinct().sorted().forEach(this::bloquearMedico);
  }

  private void bloquearMedico(Integer id) {
    var ids = jdbc.queryForList(
        "SELECT idMedico FROM MEDICO WHERE idMedico = ? FOR UPDATE",
        Integer.class,
        id
    );

    if (ids.isEmpty()) {
      throw new IllegalArgumentException(
          "Médico não encontrado.");
    }
  }
}
