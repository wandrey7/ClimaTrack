package br.com.climatrack.adapter.in.web;

import br.com.climatrack.adapter.in.web.form.EquipamentoForm;
import br.com.climatrack.application.port.in.CadastrarEquipamentoUseCase;
import br.com.climatrack.application.port.in.CadastrarEquipamentoUseCase.NovoEquipamento;
import br.com.climatrack.application.port.in.ConsultarClientesUseCase;
import br.com.climatrack.application.port.in.ConsultarEquipamentosUseCase;
import br.com.climatrack.domain.exception.NegocioException;
import br.com.climatrack.domain.model.TipoEquipamento;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EquipamentoController {

    private final CadastrarEquipamentoUseCase cadastrarEquipamento;
    private final ConsultarEquipamentosUseCase consultarEquipamentos;
    private final ConsultarClientesUseCase consultarClientes;

    public EquipamentoController(CadastrarEquipamentoUseCase cadastrarEquipamento,
                                 ConsultarEquipamentosUseCase consultarEquipamentos,
                                 ConsultarClientesUseCase consultarClientes) {
        this.cadastrarEquipamento = cadastrarEquipamento;
        this.consultarEquipamentos = consultarEquipamentos;
        this.consultarClientes = consultarClientes;
    }

    @GetMapping("/clientes/{clienteId}/equipamentos/novo")
    public String novo(@PathVariable Long clienteId, @AuthenticationPrincipal TecnicoPrincipal tecnico, Model model) {
        var cliente = consultarClientes.buscar(clienteId, tecnico.id());
        model.addAttribute("titulo", "Novo equipamento");
        model.addAttribute("cliente", cliente);
        model.addAttribute("tipos", TipoEquipamento.values());
        model.addAttribute("form", new EquipamentoForm());
        return "equipamentos/form";
    }

    @PostMapping("/clientes/{clienteId}/equipamentos")
    public String cadastrar(@PathVariable Long clienteId, @Valid @ModelAttribute("form") EquipamentoForm form,
                            BindingResult resultado, @AuthenticationPrincipal TecnicoPrincipal tecnico,
                            Model model, RedirectAttributes redirecionamento) {
        if (resultado.hasErrors()) {
            model.addAttribute("titulo", "Novo equipamento");
            model.addAttribute("cliente", consultarClientes.buscar(clienteId, tecnico.id()));
            model.addAttribute("tipos", TipoEquipamento.values());
            return "equipamentos/form";
        }
        try {
            cadastrarEquipamento.cadastrar(novoEquipamento(clienteId, form), tecnico.id());
            redirecionamento.addFlashAttribute("mensagemSucesso", "Equipamento cadastrado com sucesso.");
            return "redirect:/clientes/" + clienteId;
        } catch (NegocioException excecao) {
            resultado.reject("equipamento", excecao.getMessage());
            model.addAttribute("titulo", "Novo equipamento");
            model.addAttribute("cliente", consultarClientes.buscar(clienteId, tecnico.id()));
            model.addAttribute("tipos", TipoEquipamento.values());
            return "equipamentos/form";
        }
    }

    @GetMapping("/equipamentos/{id}/editar")
    public String editar(@PathVariable Long id, @AuthenticationPrincipal TecnicoPrincipal tecnico, Model model) {
        var equipamento = consultarEquipamentos.buscar(id, tecnico.id());
        var form = new EquipamentoForm();
        form.setTipo(equipamento.tipo().name());
        form.setMarca(equipamento.getMarca());
        form.setModelo(equipamento.getModelo());
        form.setBtus(equipamento.getBtus());
        form.setLocalInstalacao(equipamento.getLocalInstalacao());
        form.setDataInstalacao(equipamento.getDataInstalacao());
        model.addAttribute("titulo", "Editar equipamento");
        model.addAttribute("equipamentoId", id);
        model.addAttribute("clienteId", equipamento.getCliente().getId());
        model.addAttribute("cliente", equipamento.getCliente());
        model.addAttribute("tipoDescricao", equipamento.tipo().getDescricao());
        model.addAttribute("tipos", TipoEquipamento.values());
        model.addAttribute("form", form);
        return "equipamentos/form";
    }

    @PostMapping("/equipamentos/{id}")
    public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("form") EquipamentoForm form,
                            BindingResult resultado, @AuthenticationPrincipal TecnicoPrincipal tecnico,
                            Model model, RedirectAttributes redirecionamento) {
        var equipamento = consultarEquipamentos.buscar(id, tecnico.id());
        if (resultado.hasErrors()) {
            model.addAttribute("titulo", "Editar equipamento");
            model.addAttribute("equipamentoId", id);
            model.addAttribute("clienteId", equipamento.getCliente().getId());
            model.addAttribute("cliente", equipamento.getCliente());
            model.addAttribute("tipoDescricao", equipamento.tipo().getDescricao());
            model.addAttribute("tipos", TipoEquipamento.values());
            return "equipamentos/form";
        }
        try {
            cadastrarEquipamento.atualizar(id, novoEquipamento(equipamento.getCliente().getId(), form), tecnico.id());
            redirecionamento.addFlashAttribute("mensagemSucesso", "Equipamento atualizado.");
            return "redirect:/clientes/" + equipamento.getCliente().getId();
        } catch (NegocioException excecao) {
            resultado.reject("equipamento", excecao.getMessage());
            model.addAttribute("titulo", "Editar equipamento");
            model.addAttribute("equipamentoId", id);
            model.addAttribute("clienteId", equipamento.getCliente().getId());
            model.addAttribute("cliente", equipamento.getCliente());
            model.addAttribute("tipoDescricao", equipamento.tipo().getDescricao());
            model.addAttribute("tipos", TipoEquipamento.values());
            return "equipamentos/form";
        }
    }

    @PostMapping("/equipamentos/{id}/excluir")
    public String excluir(@PathVariable Long id, @AuthenticationPrincipal TecnicoPrincipal tecnico,
                          RedirectAttributes redirecionamento) {
        var equipamento = consultarEquipamentos.buscar(id, tecnico.id());
        var clienteId = equipamento.getCliente().getId();
        try {
            cadastrarEquipamento.excluir(id, tecnico.id());
            redirecionamento.addFlashAttribute("mensagemSucesso", "Equipamento excluído.");
        } catch (NegocioException excecao) {
            redirecionamento.addFlashAttribute("mensagemErro", excecao.getMessage());
        }
        return "redirect:/clientes/" + clienteId;
    }

    private NovoEquipamento novoEquipamento(Long clienteId, EquipamentoForm form) {
        return new NovoEquipamento(clienteId, form.getTipo(), form.getMarca(), form.getModelo(),
                form.getBtus(), form.getLocalInstalacao(), form.getDataInstalacao());
    }
}
