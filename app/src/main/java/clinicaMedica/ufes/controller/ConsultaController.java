
package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.Consulta;
import clinicaMedica.ufes.repository.ConsultaRepository;
import clinicaMedica.ufes.repository.MedicoRepository;
import clinicaMedica.ufes.repository.PacienteRepository;
import clinicaMedica.ufes.service.ConsultaService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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
      consultaService.salvar(consulta, idPaciente, idMedico);

      attr.addFlashAttribute("sucesso",
          "Consulta salva com sucesso!");

    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());
      return retorno;

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível agendar. Verifique a disponibilidade.");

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

    if (consulta == null || !consultaService.podeAlterar(consulta)) {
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
      consultaService.excluir(id);

      attr.addFlashAttribute("sucesso",
          "Consulta excluída com sucesso!");

    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());
    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível excluir a consulta. Verifique os registros vinculados.");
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
    try {
      consultaService.cancelar(id);

      attr.addFlashAttribute("sucesso",
          "Consulta cancelada. Horário liberado!");

    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());
    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível cancelar a consulta.");
    }

    return "redirect:/consultas";
  }


  @PostMapping("/status/{id}")
  public String alterarStatus(
      @PathVariable("id") Integer id,
      @RequestParam("status") String status,
      RedirectAttributes attr
  ) {
    try {
      consultaService.alterarStatus(id, status);

      attr.addFlashAttribute("sucesso",
          "Status atualizado com sucesso!");

    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());
    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível atualizar o status.");

    }

    return "redirect:/consultas";
  }
}
