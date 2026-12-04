
package clinicaMedica.ufes.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.sql.Timestamp;
import java.util.List;
import java.util.TreeSet;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ConsultaService {

  private final JdbcTemplate jdbc;

  public ConsultaService(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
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
            .toLocalDateTime()
            .toLocalTime(),
        idMedico,
        Timestamp.valueOf(data.atStartOfDay()),
        Timestamp.valueOf(data.plusDays(1).atStartOfDay())
    );

    var horarios = new TreeSet<String>();
    var formato = DateTimeFormatter.ofPattern("HH:mm");
    var agora = LocalDateTime.now();

    for (LocalTime[] intervalo : disponibilidades) {

      LocalDateTime inicio = data.atTime(intervalo[0]);
      LocalDateTime fim = data.atTime(intervalo[1]);

      if (inicio.getSecond() != 0) {
        inicio = inicio.plusMinutes(1).withSecond(0);
      }

      for (LocalDateTime horario = inicio;
           horario.isBefore(fim);
           horario = horario.plusMinutes(30)) {

        if (horario.isAfter(agora) &&
            !ocupados.contains(horario.toLocalTime())) {

          horarios.add(horario.format(formato));
        }
      }
    }

    return List.copyOf(horarios);
  }
}

