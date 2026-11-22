package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.Paciente;
import clinicaMedica.ufes.repository.PacienteRepository;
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
        try {
            if (paciente.getIdPaciente() == null && pacienteRepo.existsByCpfPaciente(paciente.getCpfPaciente())) {
                attr.addFlashAttribute("erro", "Já existe um paciente cadastrado com este CPF.");
                return "redirect:/pacientes/novo";
            }
            pacienteRepo.save(paciente);
            attr.addFlashAttribute("sucesso", "Paciente salvo com sucesso!");
        } catch (DataAccessException ex) {
            attr.addFlashAttribute("erro", "Erro ao salvar paciente: " + ex.getMostSpecificCause().getMessage());
            return "redirect:/pacientes/novo";
        }
        return "redirect:/pacientes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("paciente", pacienteRepo.findById(id).orElseThrow());
        return "pacientes/form";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes attr) {
        try {
            pacienteRepo.deleteById(id);
            attr.addFlashAttribute("sucesso", "Paciente excluído com sucesso!");
        } catch (DataAccessException ex) {
            attr.addFlashAttribute("erro", "Não é possível excluir: este paciente possui prontuário ou consultas vinculadas.");
        }
        return "redirect:/pacientes";
    }
}