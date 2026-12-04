
package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.DisponibilidadeMedica;
import clinicaMedica.ufes.repository.DisponibilidadeMedicaRepository;
import clinicaMedica.ufes.repository.MedicoRepository;

import java.util.Set;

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

  private static final Set<String> DIAS_VALIDOS = Set.of(
      "Segunda", "Terca", "Quarta",
      "Quinta", "Sexta", "Sabado", "Domingo"
      );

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

  @PostMapping("/salvar")
  public String salvar(
      @ModelAttribute DisponibilidadeMedica disponibilidade,
      @RequestParam("idMedico") Integer idMedico,
      RedirectAttributes attr
      ) {
    try {
      var medico = medicoRepo.findById(idMedico)
        .orElseThrow(() ->
            new IllegalArgumentException("Médico não encontrado."));

      if (disponibilidade.getIdDisponibilidade() != null) {
        throw new IllegalArgumentException(
            "A edição de disponibilidades ainda não está habilitada.");
      }

      if (disponibilidade.getDiaSemana() == null ||
          !DIAS_VALIDOS.contains(disponibilidade.getDiaSemana())) {

        throw new IllegalArgumentException(
            "Selecione um dia da semana válido.");
          }

      if (disponibilidade.getHoraInicio() == null ||
          disponibilidade.getHoraFim() == null) {

        throw new IllegalArgumentException(
            "Informe os horários de atendimento.");
          }

      if (!disponibilidade.getHoraInicio()
          .isBefore(disponibilidade.getHoraFim())) {

        throw new IllegalArgumentException(
            "O horário inicial deve ser anterior ao horário final.");
          }


      if (dispRepo
          .existsByMedico_IdMedicoAndDiaSemanaAndHoraInicioLessThanAndHoraFimGreaterThan(
            idMedico,
            disponibilidade.getDiaSemana(),
            disponibilidade.getHoraFim(),
            disponibilidade.getHoraInicio()
            )) {
        throw new IllegalArgumentException(
            "O médico já possui disponibilidade nesse intervalo.");
            }

      disponibilidade.setMedico(medico);

      dispRepo.save(disponibilidade);

      attr.addFlashAttribute("sucesso",
          "Disponibilidade cadastrada com sucesso!");

    } catch (IllegalArgumentException ex) {
      attr.addFlashAttribute("erro", ex.getMessage());
      return "redirect:/disponibilidades/nova";

    } catch (DataAccessException ex) {
      attr.addFlashAttribute("erro",
          "Não foi possível salvar a disponibilidade.");

      return "redirect:/disponibilidades/nova";
    }

    return "redirect:/disponibilidades";
      }
}

