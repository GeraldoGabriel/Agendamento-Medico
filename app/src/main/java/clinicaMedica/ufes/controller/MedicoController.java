
package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.Medico;
import clinicaMedica.ufes.repository.EspecialidadeRepository;
import clinicaMedica.ufes.repository.MedicoRepository;

import clinicaMedica.ufes.service.MedicoService;

import java.util.HashSet;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/medicos")
public class MedicoController {

  @Autowired
  private MedicoRepository medicoRepo;

  @Autowired
  private MedicoService medicoService;

  @Autowired
  private EspecialidadeRepository especialidadeRepo;

  @GetMapping
  public String listar(Model model) {
    model.addAttribute("medicos", medicoRepo.findAll());
    return "medicos/lista";
  }

  @GetMapping("/novo")
  public String novo(Model model) {
    model.addAttribute("medico", new Medico());
    model.addAttribute("todasEspecialidades",
        especialidadeRepo.findAll());

    return "medicos/form";
  }

  @PostMapping("/salvar")
  public String salvar(
      @ModelAttribute Medico medico,
      @RequestParam(name = "especialidadeIds", required = false)
      List<Integer> especialidadeIds,
      RedirectAttributes attr
  ) {
    Integer id = medico.getIdMedico();
    String retorno = id == null ? "redirect:/medicos/novo" : "redirect:/medicos/editar/" + id;

    try {
      if (medico.getNomeMedico() == null || medico.getNomeMedico().isBlank()
          || medico.getCrmMedico() == null || medico.getCrmMedico().isBlank()) {
        throw new IllegalArgumentException("Preencha nome e CRM.");
      }
      if (id != null && !medicoRepo.existsById(id)) {
        attr.addFlashAttribute("erro", "Médico não encontrado.");
        return "redirect:/medicos";
      }
      if (especialidadeIds == null || especialidadeIds.isEmpty()
          || especialidadeIds.contains(null)) {
        throw new IllegalArgumentException("Selecione pelo menos uma especialidade válida.");
      }
      var ids = new HashSet<>(especialidadeIds);
      var especialidades = especialidadeRepo.findAllById(ids);
      if (especialidades.size() != ids.size()) {
        throw new IllegalArgumentException("Uma das especialidades selecionadas não existe.");
      }

      if (medico.getIdMedico() == null &&
          medicoRepo.existsByCrmMedico(medico.getCrmMedico())) {

        attr.addFlashAttribute("erro",
            "Já existe um médico cadastrado com este CRM.");

        return "redirect:/medicos/novo";
      }

      medico.setEspecialidades(especialidades);

      medicoRepo.save(medico);

      attr.addFlashAttribute("sucesso",
          "Médico salvo com sucesso!");

    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());
      return retorno;
    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível salvar o médico. Verifique os campos e a unicidade do CRM.");
      return retorno;
    }

    return "redirect:/medicos";
  }

  @GetMapping("/editar/{id}")
  public String editar(@PathVariable Integer id, Model model, RedirectAttributes attr) {
    var medico = medicoRepo.findById(id).orElse(null);
    if (medico == null) {
      attr.addFlashAttribute("erro", "Médico não encontrado.");
      return "redirect:/medicos";
    }
    model.addAttribute("medico", medico);

    model.addAttribute("todasEspecialidades",
        especialidadeRepo.findAll());

    return "medicos/form";
  }

  @PostMapping("/excluir/{id}")
  public String excluir(
      @PathVariable Integer id,
      RedirectAttributes attr
  ) {
    try {
      medicoService.excluir(id);

      attr.addFlashAttribute("sucesso",
          "Médico excluído com sucesso!");

    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não é possível excluir: médico possui registros vinculados.");
    }

    return "redirect:/medicos";
  }
}

