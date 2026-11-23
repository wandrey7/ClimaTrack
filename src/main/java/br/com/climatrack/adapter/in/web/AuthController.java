package br.com.climatrack.adapter.in.web;

import br.com.climatrack.adapter.in.web.form.TecnicoForm;
import br.com.climatrack.application.port.in.CadastrarTecnicoUseCase;
import br.com.climatrack.domain.exception.NegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final CadastrarTecnicoUseCase cadastrarTecnico;

    public AuthController(CadastrarTecnicoUseCase cadastrarTecnico) {
        this.cadastrarTecnico = cadastrarTecnico;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/cadastro")
    public String formulario(Model model) {
        model.addAttribute("form", new TecnicoForm());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("form") TecnicoForm form, BindingResult resultado,
                            RedirectAttributes redirecionamento) {
        if (resultado.hasErrors()) {
            return "cadastro";
        }
        try {
            cadastrarTecnico.cadastrar(form.getNome(), form.getEmail(), form.getSenha());
        } catch (NegocioException excecao) {
            resultado.reject("cadastro", excecao.getMessage());
            return "cadastro";
        }
        redirecionamento.addFlashAttribute("mensagemSucesso", "Conta criada! Faça login para começar.");
        return "redirect:/login";
    }
}
