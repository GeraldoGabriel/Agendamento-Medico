package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.DisponibilidadeMedica;
import clinicaMedica.ufes.repository.DisponibilidadeMedicaRepository;
import clinicaMedica.ufes.repository.MedicoRepository;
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

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("disponibilidades", dispRepo.findAll());
        return "disponibilidades/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("disponibilidade", new DisponibilidadeMedica());
        model.addAttribute("medicos", medicoRepo.findAll());
        return "disponibilidades/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute DisponibilidadeMedica disponibilidade, RedirectAttributes attr) {
        try {
            dispRepo.save(disponibilidade);
            attr.addFlashAttribute("sucesso", "Horário de disponibilidade salvo!");
        } catch (DataAccessException ex) {
            attr.addFlashAttribute("erro", "Erro ao salvar disponibilidade (verifique se hora início < hora fim): " + ex.getMostSpecificCause().getMessage());
            return "redirect:/disponibilidades/nova";
        }
        return "redirect:/disponibilidades";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("disponibilidade", dispRepo.findById(id).orElseThrow());
        model.addAttribute("medicos", medicoRepo.findAll());
        return "disponibilidades/form";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes attr) {
        dispRepo.deleteById(id);
        attr.addFlashAttribute("sucesso", "Disponibilidade removida!");
        return "redirect:/disponibilidades";
    }
}