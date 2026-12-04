
package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.Medico;
import clinicaMedica.ufes.repository.EspecialidadeRepository;
import clinicaMedica.ufes.repository.MedicoRepository;

import clinicaMedica.ufes.service.MedicoService;

import java.util.ArrayList;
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
    try {
      if (medico.getIdMedico() == null &&
          medicoRepo.existsByCrmMedico(medico.getCrmMedico())) {

        attr.addFlashAttribute("erro",
            "Já existe um médico cadastrado com este CRM.");

        return "redirect:/medicos/novo";
      }

      medico.setEspecialidades(
          especialidadeIds == null
              ? new ArrayList<>()
              : especialidadeRepo.findAllById(especialidadeIds)
      );

      medicoRepo.save(medico);

      attr.addFlashAttribute("sucesso",
          "Médico salvo com sucesso!");

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível salvar o médico.");

      return "redirect:/medicos/novo";
    }

    return "redirect:/medicos";
  }

  @GetMapping("/editar/{id}")
  public String editar(@PathVariable Integer id, Model model) {
    model.addAttribute("medico",
        medicoRepo.findById(id).orElseThrow());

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

