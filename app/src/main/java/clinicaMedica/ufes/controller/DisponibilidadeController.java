package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.DisponibilidadeMedica;
import clinicaMedica.ufes.repository.DisponibilidadeMedicaRepository;
import clinicaMedica.ufes.repository.MedicoRepository;
import clinicaMedica.ufes.service.DisponibilidadeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/disponibilidades")
public class DisponibilidadeController {

  @Autowired
  private DisponibilidadeMedicaRepository dispRepo;

  @Autowired
  private MedicoRepository medicoRepo;

  @Autowired
  private DisponibilidadeService service;

  @GetMapping
  public String listar(Model model) {
    model.addAttribute("disponibilidades", dispRepo.findAll());
    return "disponibilidades/lista";
  }

  @GetMapping("/nova")
  public String nova(Model model) {
    model.addAttribute("disponibilidade",
        new DisponibilidadeMedica());
    model.addAttribute("medicos", medicoRepo.findAll());

    return "disponibilidades/form";
  }

  @GetMapping("/editar/{id}")
  public String editar(
      @PathVariable("id") Integer id,
      Model model,
      RedirectAttributes attr
  ) {
    var registro = dispRepo.findById(id).orElse(null);

    if (registro == null) {
      attr.addFlashAttribute("erro",
          "Disponibilidade não encontrada.");

      return "redirect:/disponibilidades";
    }

    model.addAttribute("disponibilidade", registro);
    model.addAttribute("medicos", medicoRepo.findAll());

    return "disponibilidades/form";
  }

  @PostMapping("/salvar")
  public String salvar(
      @ModelAttribute DisponibilidadeMedica disponibilidade,
      @RequestParam("idMedico") Integer idMedico,
      RedirectAttributes attr
  ) {
    String retorno = disponibilidade.getIdDisponibilidade() == null
        ? "redirect:/disponibilidades/nova"
        : "redirect:/disponibilidades/editar/"
            + disponibilidade.getIdDisponibilidade();

    try {
      service.salvar(disponibilidade, idMedico);

      attr.addFlashAttribute("sucesso",
          "Disponibilidade salva com sucesso!");

    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());
      return retorno;

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível salvar a disponibilidade.");
      return retorno;
    }

    return "redirect:/disponibilidades";
  }

  @PostMapping("/excluir/{id}")
  public String excluir(
      @PathVariable("id") Integer id,
      RedirectAttributes attr
  ) {
    try {
      service.excluir(id);

      attr.addFlashAttribute("sucesso",
          "Disponibilidade excluída com sucesso!");

    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível excluir a disponibilidade.");
    }

    return "redirect:/disponibilidades";
  }
}
