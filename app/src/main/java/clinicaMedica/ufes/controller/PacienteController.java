package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.Paciente;
import clinicaMedica.ufes.service.PacienteService;
import clinicaMedica.ufes.repository.PacienteRepository;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pacientes")
public class PacienteController {

  @Autowired
  private PacienteRepository pacienteRepo;

  @Autowired
  private PacienteService pacienteService;

  @ModelAttribute("dataAtual")
  public LocalDate dataAtual() {
    return LocalDate.now();
  }

  @GetMapping
  public String listar(Model model) {
    model.addAttribute("pacientes", pacienteRepo.findAll());
    return "pacientes/lista";
  }

  @GetMapping("/novo")
  public String novo(Model model) {
    model.addAttribute("paciente", new Paciente());
    return "pacientes/form";
  }

  @PostMapping("/salvar")
  public String salvar(@ModelAttribute Paciente paciente, RedirectAttributes attr) {
    Integer id = paciente.getIdPaciente();
    String retorno = id == null ? "redirect:/pacientes/novo" : "redirect:/pacientes/editar/" + id;
    try {
      if (paciente.getCpfPaciente() == null || !paciente.getCpfPaciente().matches("[0-9]{11}")) {
        throw new IllegalArgumentException("Informe um CPF com 11 dígitos.");
      }
      if (paciente.getNomePaciente() == null || paciente.getNomePaciente().isBlank()
          || paciente.getDtNascimento() == null || paciente.getTelefonePaciente() == null
          || paciente.getTelefonePaciente().isBlank()) {
        throw new IllegalArgumentException("Preencha nome, data de nascimento e telefone.");
      }
      if (paciente.getDtNascimento().isAfter(dataAtual())) {
        throw new IllegalArgumentException("A data de nascimento não pode ser futura.");
      }
      String email = paciente.getEmailPaciente();
      if (email != null && !email.isBlank()
          && !email.matches("[^\\s@]+@[^\\s@]+")) {
        throw new IllegalArgumentException("Informe um e-mail válido.");
      }
      if (id != null && !pacienteRepo.existsById(id)) {
        attr.addFlashAttribute("erro", "Paciente não encontrado.");
        return "redirect:/pacientes";
      }
      if (paciente.getIdPaciente() == null && pacienteRepo.existsByCpfPaciente(paciente.getCpfPaciente())) {
        attr.addFlashAttribute("erro", "Já existe um paciente cadastrado com este CPF.");
        return "redirect:/pacientes/novo";
      }
      pacienteRepo.save(paciente);
      attr.addFlashAttribute("sucesso", "Paciente salvo com sucesso!");
    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());
      return retorno;
    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro", "Não foi possível salvar o paciente. Verifique os campos e a unicidade do CPF.");
      return retorno;
    }
    return "redirect:/pacientes";
  }

  @GetMapping("/editar/{id}")
  public String editar(@PathVariable Integer id, Model model, RedirectAttributes attr) {
    var paciente = pacienteRepo.findById(id).orElse(null);
    if (paciente == null) {
      attr.addFlashAttribute("erro", "Paciente não encontrado.");
      return "redirect:/pacientes";
    }
    model.addAttribute("paciente", paciente);
    return "pacientes/form";
  }

  @PostMapping("/excluir/{id}")
  public String excluir(@PathVariable Integer id, RedirectAttributes attr) {
    try {
      pacienteService.excluir(id);

      attr.addFlashAttribute("sucesso",
          "Paciente excluído com sucesso!");

    } catch (IllegalStateException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível excluir o paciente.");
    }

    return "redirect:/pacientes";
  }

}
