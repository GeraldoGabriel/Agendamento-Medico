
package clinicaMedica.ufes.service;

import clinicaMedica.ufes.model.Consulta;
import clinicaMedica.ufes.repository.ConsultaRepository;
import clinicaMedica.ufes.repository.MedicoRepository;
import clinicaMedica.ufes.repository.PacienteRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.sql.Timestamp;
import java.util.List;
import java.util.TreeSet;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultaService {

  private final JdbcTemplate jdbc;

  private final ConsultaRepository consultaRepo;
  private final PacienteRepository pacienteRepo;
  private final MedicoRepository medicoRepo;
  private final MedicoService medicoService;

  public ConsultaService(JdbcTemplate jdbc, ConsultaRepository consultaRepo,
      PacienteRepository pacienteRepo, MedicoRepository medicoRepo, MedicoService medicoService) {
    this.jdbc = jdbc;
    this.consultaRepo = consultaRepo;
    this.pacienteRepo = pacienteRepo;
    this.medicoRepo = medicoRepo;
    this.medicoService = medicoService;
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public void salvar(Consulta dados, Integer idPaciente, Integer idMedico) {
    Consulta registro = dados.getIdConsulta() == null
        ? new Consulta() : buscarComBloqueio(dados.getIdConsulta());

    if (!podeAlterar(registro)) {
      throw new IllegalArgumentException("Esta consulta não pode ser alterada.");
    }

    Integer idAtual = registro.getMedico() == null ? idMedico : registro.getMedico().getIdMedico();
    medicoService.bloquearAgenda(idAtual, idMedico);

    var paciente = pacienteRepo.findById(idPaciente)
        .orElseThrow(() -> new IllegalArgumentException("Paciente não encontrado."));
    var medico = medicoRepo.findById(idMedico).orElseThrow();
    LocalDateTime horario = dados.getDataHoraConsulta();

    if (horario == null) {
      throw new IllegalArgumentException("Selecione um horário.");
    }

    if (!horario.equals(registro.getDataHoraConsulta()) || !idAtual.equals(idMedico)) {
      String hora = horario.format(DateTimeFormatter.ofPattern("HH:mm"));
      if (!naGrade(horario.toLocalTime())
          || !horariosDisponiveis(idMedico, horario.toLocalDate()).contains(hora)) {
        throw new IllegalArgumentException("O horário selecionado não está disponível.");
      }
    }

    registro.setPaciente(paciente);
    registro.setMedico(medico);
    registro.setDataHoraConsulta(horario);
    registro.setObservacaoConsulta(dados.getObservacaoConsulta());
    consultaRepo.saveAndFlush(registro);
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public void cancelar(Integer id) {
    var consulta = buscarComBloqueio(id);
    if (!podeAlterar(consulta)) {
      throw new IllegalArgumentException("Esta consulta não pode ser cancelada.");
    }
    bloquearAgenda(consulta);
    consulta.setStatusConsulta("Cancelada");
    consultaRepo.saveAndFlush(consulta);
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public void alterarStatus(Integer id, String status) {
    var consulta = buscarComBloqueio(id);
    if (!podeAlterar(consulta)) {
      throw new IllegalArgumentException("Esta consulta já foi encerrada.");
    }

    boolean permitido = switch (status) {
      case "Confirmada" -> "Agendada".equals(consulta.getStatusConsulta());
      case "Realizada", "Faltou" -> !consulta.getDataHoraConsulta().isAfter(LocalDateTime.now());
      default -> false;
    };
    if (!permitido) {
      throw new IllegalArgumentException("Alteração de status não permitida.");
    }

    bloquearAgenda(consulta);
    consulta.setStatusConsulta(status);
    consultaRepo.saveAndFlush(consulta);
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public void excluir(Integer id) {
    var consulta = buscarComBloqueio(id);
    bloquearAgenda(consulta);
    consultaRepo.delete(consulta);
    consultaRepo.flush();
  }

  private Consulta buscarComBloqueio(Integer id) {
    var ids = jdbc.queryForList(
        "SELECT idConsulta FROM CONSULTA WHERE idConsulta = ? FOR UPDATE",
        Integer.class, id);
    if (ids.isEmpty()) {
      throw new IllegalArgumentException("Consulta não encontrada.");
    }
    return consultaRepo.findById(id).orElseThrow();
  }

  private void bloquearAgenda(Consulta consulta) {
    Integer idMedico = consulta.getMedico().getIdMedico();
    medicoService.bloquearAgenda(idMedico, idMedico);
  }

  public boolean podeAlterar(Consulta consulta) {
    return "Agendada".equals(consulta.getStatusConsulta())
        || "Confirmada".equals(consulta.getStatusConsulta());
  }

  static boolean naGrade(LocalTime hora) {
    return hora.getMinute() % 30 == 0 && hora.getSecond() == 0 && hora.getNano() == 0;
  }

  public List<String> horariosDisponiveis(
      Integer idMedico, LocalDate data
  ) {
    if (data.isBefore(LocalDate.now())) {
      return List.of();
    }

    String diaSemana = switch (data.getDayOfWeek()) {
      case MONDAY -> "Segunda";
      case TUESDAY -> "Terca";
      case WEDNESDAY -> "Quarta";
      case THURSDAY -> "Quinta";
      case FRIDAY -> "Sexta";
      case SATURDAY -> "Sabado";
      case SUNDAY -> "Domingo";
    };

    var disponibilidades = jdbc.query(
        """
        SELECT horaInicio, horaFim
        FROM DISPONIBILIDADE_MEDICA
        WHERE idMedico = ?
          AND diaSemana = ?
        """,
        (rs, linha) -> new LocalTime[] {
          rs.getTime("horaInicio").toLocalTime(),
          rs.getTime("horaFim").toLocalTime()
        },
        idMedico, diaSemana
    );

    var ocupados = jdbc.query(
        """
        SELECT dataHoraConsultaAtiva
        FROM CONSULTA
        WHERE idMedico = ?
          AND dataHoraConsultaAtiva >= ?
          AND dataHoraConsultaAtiva < ?
        """,
        (rs, linha) -> rs
            .getTimestamp("dataHoraConsultaAtiva")
            .toLocalDateTime(),
        idMedico,
        Timestamp.valueOf(data.atStartOfDay().minusMinutes(30)),
        Timestamp.valueOf(data.plusDays(1).atStartOfDay())
    );

    var horarios = new TreeSet<String>();
    var formato = DateTimeFormatter.ofPattern("HH:mm");
    var agora = LocalDateTime.now();

    for (LocalTime[] intervalo : disponibilidades) {

      LocalDateTime inicio = data.atTime(intervalo[0]);
      LocalDateTime fim = data.atTime(intervalo[1]);

      while (!naGrade(inicio.toLocalTime())) {
        inicio = inicio.plusMinutes(1).withSecond(0).withNano(0);
      }

      for (LocalDateTime horario = inicio;
           !horario.plusMinutes(30).isAfter(fim);
           horario = horario.plusMinutes(30)) {
        LocalDateTime bloco = horario;
        if (bloco.isAfter(agora) && ocupados.stream().noneMatch(ocupado ->
            ocupado.isBefore(bloco.plusMinutes(30)) && ocupado.plusMinutes(30).isAfter(bloco))) {

          horarios.add(horario.format(formato));
        }
      }
    }

    return List.copyOf(horarios);
  }
}

