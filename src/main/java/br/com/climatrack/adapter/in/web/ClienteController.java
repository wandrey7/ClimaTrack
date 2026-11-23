package br.com.climatrack.adapter.in.web;

import br.com.climatrack.adapter.in.web.form.ClienteForm;
import br.com.climatrack.application.port.in.CadastrarClienteUseCase;
import br.com.climatrack.application.port.in.CadastrarClienteUseCase.NovoCliente;
import br.com.climatrack.application.port.in.ConsultarClientesUseCase;
import br.com.climatrack.application.port.in.ConsultarEquipamentosUseCase;
import br.com.climatrack.domain.exception.NegocioException;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final CadastrarClienteUseCase cadastrarCliente;
    private final ConsultarClientesUseCase consultarClientes;
    private final ConsultarEquipamentosUseCase consultarEquipamentos;

    public ClienteController(CadastrarClienteUseCase cadastrarCliente,
                             ConsultarClientesUseCase consultarClientes,
                             ConsultarEquipamentosUseCase consultarEquipamentos) {
        this.cadastrarCliente = cadastrarCliente;
        this.consultarClientes = consultarClientes;
        this.consultarEquipamentos = consultarEquipamentos;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal TecnicoPrincipal tecnico, Model model) {
        model.addAttribute("titulo", "Clientes");
        model.addAttribute("clientes", consultarClientes.listar(tecnico.id()));
        return "clientes/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("titulo", "Novo cliente");
        model.addAttribute("form", new ClienteForm());
        return "clientes/form";
    }

    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("form") ClienteForm form, BindingResult resultado,
                            @AuthenticationPrincipal TecnicoPrincipal tecnico, Model model,
                            RedirectAttributes redirecionamento) {
        if (resultado.hasErrors()) {
            model.addAttribute("titulo", "Novo cliente");
            return "clientes/form";
        }
        try {
            var id = cadastrarCliente.cadastrar(novoCliente(form), tecnico.id());
            redirecionamento.addFlashAttribute("mensagemSucesso", "Cliente cadastrado com sucesso.");
            return "redirect:/clientes/" + id;
        } catch (NegocioException excecao) {
            resultado.reject("cliente", excecao.getMessage());
            model.addAttribute("titulo", "Novo cliente");
            return "clientes/form";
        }
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, @AuthenticationPrincipal TecnicoPrincipal tecnico, Model model) {
        var cliente = consultarClientes.buscar(id, tecnico.id());
        model.addAttribute("titulo", cliente.getNome());
        model.addAttribute("cliente", cliente);
        model.addAttribute("equipamentos", consultarEquipamentos.listarPorCliente(id, tecnico.id()));
        return "clientes/detalhe";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, @AuthenticationPrincipal TecnicoPrincipal tecnico, Model model) {
        var cliente = consultarClientes.buscar(id, tecnico.id());
        var form = new ClienteForm();
        form.setNome(cliente.getNome());
        form.setTelefone(cliente.getTelefone());
        form.setEndereco(cliente.getEndereco());
        model.addAttribute("titulo", "Editar cliente");
        model.addAttribute("clienteId", id);
        model.addAttribute("form", form);
        return "clientes/form";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ClienteForm form,
                            BindingResult resultado, @AuthenticationPrincipal TecnicoPrincipal tecnico,
                            Model model, RedirectAttributes redirecionamento) {
        if (resultado.hasErrors()) {
            model.addAttribute("titulo", "Editar cliente");
            model.addAttribute("clienteId", id);
            return "clientes/form";
        }
        try {
            cadastrarCliente.atualizar(id, novoCliente(form), tecnico.id());
            redirecionamento.addFlashAttribute("mensagemSucesso", "Cliente atualizado.");
            return "redirect:/clientes/" + id;
        } catch (NegocioException excecao) {
            resultado.reject("cliente", excecao.getMessage());
            model.addAttribute("titulo", "Editar cliente");
            model.addAttribute("clienteId", id);
            return "clientes/form";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, @AuthenticationPrincipal TecnicoPrincipal tecnico,
                          RedirectAttributes redirecionamento) {
        try {
            cadastrarCliente.excluir(id, tecnico.id());
            redirecionamento.addFlashAttribute("mensagemSucesso", "Cliente excluído.");
        } catch (NegocioException excecao) {
            redirecionamento.addFlashAttribute("mensagemErro", excecao.getMessage());
            return "redirect:/clientes/" + id;
        }
        return "redirect:/clientes";
    }

    private NovoCliente novoCliente(ClienteForm form) {
        return new NovoCliente(form.getNome(), form.getTelefone(), form.getEndereco());
    }
}
