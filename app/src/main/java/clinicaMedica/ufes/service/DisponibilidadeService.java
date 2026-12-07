package clinicaMedica.ufes.service;

import clinicaMedica.ufes.model.DisponibilidadeMedica;
import clinicaMedica.ufes.repository.DisponibilidadeMedicaRepository;
import clinicaMedica.ufes.repository.MedicoRepository;

import java.sql.Time;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

@Service
public class DisponibilidadeService {

  private final DisponibilidadeMedicaRepository dispRepo;
  private final MedicoRepository medicoRepo;
  private final JdbcTemplate jdbc;
  private final MedicoService medicoService;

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
      JdbcTemplate jdbc,
      MedicoService medicoService
  ) {
    this.dispRepo = dispRepo;
    this.medicoRepo = medicoRepo;
    this.jdbc = jdbc;
    this.medicoService = medicoService;
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public void salvar(
      DisponibilidadeMedica dados,
      Integer idMedico
  ) {
    if (dados.getDiaSemana() == null ||
        !DIAS.containsKey(dados.getDiaSemana())) {
      throw new IllegalArgumentException("Dia inválido.");
    }

    if (dados.getHoraInicio() == null ||
        dados.getHoraFim() == null ||
        !dados.getHoraInicio().isBefore(dados.getHoraFim())) {
      throw new IllegalArgumentException("Intervalo inválido.");
    }

    if (!ConsultaService.naGrade(dados.getHoraInicio())
        || !ConsultaService.naGrade(dados.getHoraFim())) {
      throw new IllegalArgumentException("Use horários em intervalos de 30 minutos.");
    }

    Integer id = dados.getIdDisponibilidade();
    var registro = id == null ? new DisponibilidadeMedica() : buscarComBloqueio(id);
    Integer idAtual = id == null ? idMedico : registro.getMedico().getIdMedico();
    medicoService.bloquearAgenda(idAtual, idMedico);
    var medico = medicoRepo.findById(idMedico).orElseThrow();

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

    if (id != null) {
      boolean preservaExpediente =
          idAtual.equals(idMedico)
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

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public void excluir(Integer id) {
    var registro = buscarComBloqueio(id);
    Integer idMedico = registro.getMedico().getIdMedico();
    medicoService.bloquearAgenda(idMedico, idMedico);

    verificarConsultas(registro);

    dispRepo.delete(registro);
    dispRepo.flush();
  }

  private DisponibilidadeMedica buscarComBloqueio(Integer id) {
    var ids = jdbc.queryForList(
        "SELECT idDisponibilidade FROM DISPONIBILIDADE_MEDICA WHERE idDisponibilidade = ? FOR UPDATE",
        Integer.class, id);
    if (ids.isEmpty()) {
      throw new IllegalArgumentException("Disponibilidade não encontrada.");
    }
    return dispRepo.findById(id).orElseThrow();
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
        "AND statusConsulta <> ?",
        Long.class,
        registro.getMedico().getIdMedico(),
        DIAS.get(registro.getDiaSemana()),
        Time.valueOf(registro.getHoraInicio()),
        Time.valueOf(registro.getHoraFim()),
        "Cancelada"
    );

    if (quantidade != null && quantidade > 0) {
      throw new IllegalArgumentException(
          "Existem consultas vinculadas a esse expediente.");
    }
  }
}
