package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.Consulta;
import clinicaMedica.ufes.repository.ConsultaRepository;
import clinicaMedica.ufes.repository.MedicoRepository;
import clinicaMedica.ufes.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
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

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("consultas", consultaRepo.findAll());
        return "consultas/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("consulta", new Consulta());
        model.addAttribute("pacientes", pacienteRepo.findAll());
        model.addAttribute("medicos", medicoRepo.findAll());
        return "consultas/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Consulta consulta, RedirectAttributes attr) {
        try {
            consultaRepo.save(consulta);
            attr.addFlashAttribute("sucesso", "Consulta salva com sucesso!");
        } catch (DataAccessException ex) {
            // Captura diretamente as mensagens das triggers e constraints do MySQL
            String mensagemBanco = ex.getMostSpecificCause().getMessage();
            attr.addFlashAttribute("erro", "Não foi possível agendar: " + mensagemBanco);
            return "redirect:/consultas/nova";
        }
        return "redirect:/consultas";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("consulta", consultaRepo.findById(id).orElseThrow());
        model.addAttribute("pacientes", pacienteRepo.findAll());
        model.addAttribute("medicos", medicoRepo.findAll());
        return "consultas/form";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes attr) {
        try {
            consultaRepo.deleteById(id);
            attr.addFlashAttribute("sucesso", "Consulta excluída com sucesso!");
        } catch (DataAccessException ex) {
            attr.addFlashAttribute("erro", "Não é possível excluir consulta que já possui atendimento ou pagamento registrado.");
        }
        return "redirect:/consultas";
    }
}