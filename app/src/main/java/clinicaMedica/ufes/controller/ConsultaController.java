
package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.Consulta;
import clinicaMedica.ufes.repository.ConsultaRepository;
import clinicaMedica.ufes.repository.MedicoRepository;
import clinicaMedica.ufes.repository.PacienteRepository;
import clinicaMedica.ufes.service.ConsultaService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

  @Autowired
  private ConsultaRepository consultaRepo;

  @Autowired
  private PacienteRepository pacienteRepo;

  @Autowired
  private MedicoRepository medicoRepo;

  @Autowired
  private ConsultaService consultaService;

  @GetMapping
  public String listar(Model model) {
    model.addAttribute("consultas", consultaRepo.findAll());
    model.addAttribute("agora", LocalDateTime.now());
    return "consultas/lista";
  }

  @GetMapping("/nova")
  public String nova(Model model) {
    model.addAttribute("consulta", new Consulta());
    carregarOpcoes(model);
    return "consultas/form";
  }

  @GetMapping("/horarios")
  @ResponseBody
  public List<String> horarios(
      @RequestParam("idMedico") Integer idMedico,
      @RequestParam("data")
      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
      LocalDate data
  ) {
    return consultaService.horariosDisponiveis(idMedico, data);
  }

  @PostMapping("/salvar")
  public String salvar(
      @ModelAttribute Consulta consulta,
      @RequestParam("idPaciente") Integer idPaciente,
      @RequestParam("idMedico") Integer idMedico,
      RedirectAttributes attr
  ) {
    String retorno = consulta.getIdConsulta() == null
        ? "redirect:/consultas/nova"
        : "redirect:/consultas/editar/" + consulta.getIdConsulta();

    try {
      var paciente = pacienteRepo.findById(idPaciente)
          .orElseThrow(() ->
              new IllegalArgumentException("Paciente não encontrado."));

      var medico = medicoRepo.findById(idMedico)
          .orElseThrow(() ->
              new IllegalArgumentException("Médico não encontrado."));

      LocalDateTime horario = consulta.getDataHoraConsulta();

      if (horario == null) {
        throw new IllegalArgumentException("Selecione um horário.");
      }

      Consulta registro;

      if (consulta.getIdConsulta() == null) {
        registro = new Consulta();
        registro.setStatusConsulta("Agendada");
      } else {
        registro = consultaRepo.findById(consulta.getIdConsulta())
            .orElseThrow(() ->
                new IllegalArgumentException("Consulta não encontrada."));
      }

      
      if (!podeAlterar(registro)) {
        attr.addFlashAttribute("erro",
            "Esta consulta não pode ser alterada.");
        return "redirect:/consultas";
      }

      boolean mudouHorario =
          !Objects.equals(horario, registro.getDataHoraConsulta())
          || registro.getMedico() == null
          || !Objects.equals(
              idMedico, registro.getMedico().getIdMedico());

      if (mudouHorario) {
        String hora = horario.format(
            DateTimeFormatter.ofPattern("HH:mm"));

        var disponiveis = consultaService.horariosDisponiveis(
            idMedico, horario.toLocalDate());

        if (horario.getSecond() != 0 ||
            horario.getNano() != 0 ||
            !disponiveis.contains(hora)) {
          throw new IllegalArgumentException(
              "O horário selecionado não está disponível.");
        }
      }

      registro.setPaciente(paciente);
      registro.setMedico(medico);
      registro.setDataHoraConsulta(horario);
      registro.setObservacaoConsulta(
          consulta.getObservacaoConsulta());

      consultaRepo.save(registro);

      attr.addFlashAttribute("sucesso",
          "Consulta salva com sucesso!");

    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());
      return retorno;

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível agendar. Verifique a disponibilidade.");

      ex.printStackTrace();
      return retorno;
    }

    return "redirect:/consultas";
  }

  @GetMapping("/editar/{id}")
  public String editar(
      @PathVariable("id") Integer id,
      Model model,
      RedirectAttributes attr
  ) {
    var consulta = consultaRepo.findById(id).orElse(null);

    if (consulta == null || !podeAlterar(consulta)) {
      attr.addFlashAttribute("erro",
          "Esta consulta não pode ser alterada.");
      return "redirect:/consultas";
    }

    model.addAttribute("consulta", consulta);
    carregarOpcoes(model);

    return "consultas/form";
  }

  @PostMapping("/excluir/{id}")
  public String excluir(
      @PathVariable Integer id,
      RedirectAttributes attr
  ) {
    try {
      consultaRepo.deleteById(id);

      attr.addFlashAttribute("sucesso",
          "Consulta excluída com sucesso!");

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Consulta possui registros vinculados.");
    }

    return "redirect:/consultas";
  }

  private void carregarOpcoes(Model model) {
    model.addAttribute("pacientes", pacienteRepo.findAll());
    model.addAttribute("medicos", medicoRepo.findAll());
  }

  @PostMapping("/cancelar/{id}")
  public String cancelar(
      @PathVariable("id") Integer id,
      RedirectAttributes attr
  ) {
    var consulta = consultaRepo.findById(id).orElse(null);

    if (consulta == null) {
      attr.addFlashAttribute("erro",
          "Consulta não encontrada.");

      return "redirect:/consultas";
    }

    if (!"Agendada".equals(consulta.getStatusConsulta()) &&
        !"Confirmada".equals(consulta.getStatusConsulta())) {

      attr.addFlashAttribute("erro",
          "Esta consulta não pode ser cancelada.");

      return "redirect:/consultas";
    }

    try {
      consulta.setStatusConsulta("Cancelada");
      consultaRepo.save(consulta);

      attr.addFlashAttribute("sucesso",
          "Consulta cancelada. Horário liberado!");

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível cancelar a consulta.");

      ex.printStackTrace();
    }

    return "redirect:/consultas";
  }


  @PostMapping("/status/{id}")
  public String alterarStatus(
      @PathVariable("id") Integer id,
      @RequestParam("status") String status,
      RedirectAttributes attr
  ) {
    var consulta = consultaRepo.findById(id).orElse(null);

    if (consulta == null) {
      attr.addFlashAttribute("erro", "Consulta não encontrada.");
      return "redirect:/consultas";
    }

    String atual = consulta.getStatusConsulta();

    if (!"Agendada".equals(atual) &&
        !"Confirmada".equals(atual)) {
      attr.addFlashAttribute("erro",
          "Esta consulta já foi encerrada.");
      return "redirect:/consultas";
    }

    boolean permitido = switch (status) {
      case "Confirmada" -> "Agendada".equals(atual);
      case "Realizada", "Faltou" ->
          !consulta.getDataHoraConsulta()
              .isAfter(LocalDateTime.now());
      default -> false;
    };

    if (!permitido) {
      attr.addFlashAttribute("erro",
          "Alteração de status não permitida.");
      return "redirect:/consultas";
    }

    try {
      consulta.setStatusConsulta(status);
      consultaRepo.save(consulta);

      attr.addFlashAttribute("sucesso",
          "Status atualizado com sucesso!");

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível atualizar o status.");
    }

    return "redirect:/consultas";
  }



  private boolean podeAlterar(Consulta consulta) {
    return "Agendada".equals(consulta.getStatusConsulta())
        || "Confirmada".equals(consulta.getStatusConsulta());
  }

}
