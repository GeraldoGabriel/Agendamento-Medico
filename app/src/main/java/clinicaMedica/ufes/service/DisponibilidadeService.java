package clinicaMedica.ufes.service;

import clinicaMedica.ufes.model.DisponibilidadeMedica;
import clinicaMedica.ufes.repository.DisponibilidadeMedicaRepository;
import clinicaMedica.ufes.repository.MedicoRepository;

import java.sql.Time;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

@Service
public class DisponibilidadeService {

  private final DisponibilidadeMedicaRepository dispRepo;
  private final MedicoRepository medicoRepo;
  private final JdbcTemplate jdbc;

  private static final Map<String, Integer> DIAS = Map.of(
      "Domingo", 1,
      "Segunda", 2,
      "Terca", 3,
      "Quarta", 4,
      "Quinta", 5,
      "Sexta", 6,
      "Sabado", 7
  );

  public DisponibilidadeService(
      DisponibilidadeMedicaRepository dispRepo,
      MedicoRepository medicoRepo,
      JdbcTemplate jdbc
  ) {
    this.dispRepo = dispRepo;
    this.medicoRepo = medicoRepo;
    this.jdbc = jdbc;
  }

  @Transactional
  public void salvar(
      DisponibilidadeMedica dados,
      Integer idMedico
  ) {
    var medico = medicoRepo.findById(idMedico)
        .orElseThrow(() ->
            new IllegalArgumentException("Médico não encontrado."));

    if (dados.getDiaSemana() == null ||
        !DIAS.containsKey(dados.getDiaSemana())) {
      throw new IllegalArgumentException("Dia inválido.");
    }

    if (dados.getHoraInicio() == null ||
        dados.getHoraFim() == null ||
        !dados.getHoraInicio().isBefore(dados.getHoraFim())) {
      throw new IllegalArgumentException("Intervalo inválido.");
    }

    Integer id = dados.getIdDisponibilidade();

    Long conflitos = jdbc.queryForObject(
        "SELECT COUNT(*) FROM DISPONIBILIDADE_MEDICA " +
        "WHERE idMedico = ? AND diaSemana = ? " +
        "AND horaInicio < ? AND horaFim > ? " +
        "AND idDisponibilidade <> ?",
        Long.class,
        idMedico,
        dados.getDiaSemana(),
        Time.valueOf(dados.getHoraFim()),
        Time.valueOf(dados.getHoraInicio()),
        id == null ? 0 : id
    );

    if (conflitos != null && conflitos > 0) {
      throw new IllegalArgumentException(
          "Existe uma disponibilidade nesse intervalo.");
    }

    DisponibilidadeMedica registro;

    if (id == null) {
      registro = new DisponibilidadeMedica();
    } else {
      registro = buscar(id);

      boolean preservaExpediente =
          registro.getMedico().getIdMedico().equals(idMedico)
          && registro.getDiaSemana().equals(dados.getDiaSemana())
          && !dados.getHoraInicio().isAfter(registro.getHoraInicio())
          && !dados.getHoraFim().isBefore(registro.getHoraFim());

      if (!preservaExpediente) {
        verificarConsultas(registro);
      }
    }

    registro.setMedico(medico);
    registro.setDiaSemana(dados.getDiaSemana());
    registro.setHoraInicio(dados.getHoraInicio());
    registro.setHoraFim(dados.getHoraFim());

    dispRepo.saveAndFlush(registro);
  }

  @Transactional
  public void excluir(Integer id) {
    var registro = buscar(id);

    verificarConsultas(registro);

    dispRepo.delete(registro);
    dispRepo.flush();
  }

  private DisponibilidadeMedica buscar(Integer id) {
    return dispRepo.findById(id)
        .orElseThrow(() ->
            new IllegalArgumentException(
                "Disponibilidade não encontrada."));
  }

  private void verificarConsultas(
      DisponibilidadeMedica registro
  ) {
    Long quantidade = jdbc.queryForObject(
        "SELECT COUNT(*) FROM CONSULTA " +
        "WHERE idMedico = ? " +
        "AND DAYOFWEEK(dataHoraConsulta) = ? " +
        "AND TIME(dataHoraConsulta) >= ? " +
        "AND TIME(dataHoraConsulta) < ? " +
        "AND statusConsulta IN (?, ?)",
        Long.class,
        registro.getMedico().getIdMedico(),
        DIAS.get(registro.getDiaSemana()),
        Time.valueOf(registro.getHoraInicio()),
        Time.valueOf(registro.getHoraFim()),
        "Agendada",
        "Confirmada"
    );

    if (quantidade != null && quantidade > 0) {
      throw new IllegalArgumentException(
          "Existem consultas vinculadas a esse expediente.");
    }
  }
}
