package clinicaMedica.ufes.controller;

import clinicaMedica.ufes.model.Especialidade;
import clinicaMedica.ufes.repository.EspecialidadeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/especialidades")
public class EspecialidadeController {

    @Autowired
    private EspecialidadeRepository especialidadeRepo;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("especialidades", especialidadeRepo.findAll());
        return "especialidades/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("especialidade", new Especialidade());
        return "especialidades/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Especialidade especialidade, RedirectAttributes attr) {
        try {
            if (especialidade.getNomeEspecialidade() == null
                    || especialidade.getNomeEspecialidade().isBlank()) {
                attr.addFlashAttribute("erro", "Informe o nome da especialidade.");
                return "redirect:/especialidades";
            }
            if (especialidade.getIdEspecialidade() == null &&
                    especialidadeRepo.existsByNomeEspecialidade(especialidade.getNomeEspecialidade())) {
                attr.addFlashAttribute("erro", "Especialidade já cadastrada.");
                return "redirect:/especialidades/nova";
            }
            especialidadeRepo.save(especialidade);
            attr.addFlashAttribute("sucesso", "Especialidade salva com sucesso!");
        } catch (DataAccessException ex) {
            attr.addFlashAttribute("erro", "Não foi possível salvar a especialidade.");
            return "redirect:/especialidades/nova";
        }
        return "redirect:/especialidades";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("especialidade", especialidadeRepo.findById(id).orElseThrow());
        return "especialidades/form";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes attr) {
        try {
            especialidadeRepo.deleteById(id);
            attr.addFlashAttribute("sucesso", "Especialidade excluída com sucesso!");
        } catch (DataAccessException ex) {
            attr.addFlashAttribute("erro", "Não é possível excluir especialidade vinculada a médicos.");
        }
        return "redirect:/especialidades";
    }
}