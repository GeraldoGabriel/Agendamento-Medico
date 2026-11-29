package clinicaMedica.ufes.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PacienteService {

  private final JdbcTemplate jdbc;

  public PacienteService(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  @Transactional
  public void excluir(Integer id) {
    var pacientes = jdbc.queryForList(
        "SELECT idPaciente FROM PACIENTE WHERE idPaciente = ? FOR UPDATE",
        Integer.class, id
        );

    if (pacientes.isEmpty()) {
      throw new IllegalStateException("Paciente não encontrado.");
    }

    var prontuarios = jdbc.queryForList(
        "SELECT idProntuario FROM PRONTUARIO WHERE idPaciente = ? FOR UPDATE",
        Integer.class, id
        );
    if (prontuarios.isEmpty()) {
      throw new IllegalStateException("Prontuário não encontrado.");
    }

    Integer idProntuario = prontuarios.get(0);

    if (possuiVinculo(
          "SELECT COUNT(*) FROM CONSULTA WHERE idPaciente = ?", id)) {
      throw new IllegalStateException("Paciente possui consultas vinculadas.");
          }

    if (possuiVinculo(
          "SELECT COUNT(*) FROM PACIENTE_CONVENIO WHERE idPaciente = ?", id)) {
      throw new IllegalStateException("Paciente possui convênios vinculados.");
          }

    if (possuiVinculo(
          "SELECT COUNT(*) FROM ATENDIMENTO WHERE idProntuario = ?", idProntuario)) {
      throw new IllegalStateException("Paciente possui atendimentos vinculados.");
          }

    int removidos = jdbc.update(
        "DELETE FROM PRONTUARIO WHERE idProntuario = ? AND observacaoGeral IS NULL",
        idProntuario
        );

    if (removidos == 0) {
      throw new IllegalStateException("Paciente possui observações no prontuário.");
    }

    jdbc.update(
        "DELETE FROM PACIENTE WHERE idPaciente = ?", id
        );
  }

  private boolean possuiVinculo(String sql, Integer id) {
    return jdbc.queryForObject(sql, Long.class, id) > 0;
  }
}


