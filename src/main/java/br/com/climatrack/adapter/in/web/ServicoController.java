package br.com.climatrack.adapter.in.web;

import br.com.climatrack.adapter.in.web.form.ServicoForm;
import br.com.climatrack.application.port.in.ConsultarEquipamentosUseCase;
import br.com.climatrack.application.port.in.FinalizarServicoUseCase;
import br.com.climatrack.application.port.in.FinalizarServicoUseCase.NovoServico;
import br.com.climatrack.domain.exception.NegocioException;
import br.com.climatrack.domain.model.Equipamento;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/servicos")
public class ServicoController {

    private final FinalizarServicoUseCase finalizarServico;
    private final ConsultarEquipamentosUseCase consultarEquipamentos;

    public ServicoController(FinalizarServicoUseCase finalizarServico,
                             ConsultarEquipamentosUseCase consultarEquipamentos) {
        this.finalizarServico = finalizarServico;
        this.consultarEquipamentos = consultarEquipamentos;
    }

    @GetMapping("/novo")
    public String novo(@RequestParam Long equipamentoId, @AuthenticationPrincipal TecnicoPrincipal tecnico,
                       Model model) {
        var equipamento = consultarEquipamentos.buscar(equipamentoId, tecnico.id());
        var form = new ServicoForm();
        form.setEquipamentoId(equipamentoId);
        model.addAttribute("titulo", "Registrar serviço");
        model.addAttribute("equipamento", equipamento);
        model.addAttribute("checklist", equipamento.checklist());
        model.addAttribute("form", form);
        return "servicos/form";
    }

    @PostMapping
    public String finalizar(@Valid @ModelAttribute("form") ServicoForm form, BindingResult resultado,
                            @AuthenticationPrincipal TecnicoPrincipal tecnico, Model model,
                            RedirectAttributes redirecionamento) {
        // Garante que o equipamento pertence ao tecnico logado.
        var equipamento = consultarEquipamentos.buscar(form.getEquipamentoId(), tecnico.id());
        if (resultado.hasErrors()) {
            return formularioComErro(equipamento, form, model);
        }
        try {
            finalizarServico.finalizar(new NovoServico(form.getEquipamentoId(), form.getValor(),
                    form.getObservacoes(), form.getItensExecutados()), tecnico.id());
        } catch (NegocioException excecao) {
            resultado.reject("servico", excecao.getMessage());
            return formularioComErro(equipamento, form, model);
        }
        redirecionamento.addFlashAttribute("mensagemSucesso", "Serviço finalizado e garantia registrada.");
        return "redirect:/equipamentos/" + equipamento.getId() + "/historico";
    }

    private String formularioComErro(Equipamento equipamento,
                                     ServicoForm form, Model model) {
        model.addAttribute("titulo", "Registrar serviço");
        model.addAttribute("equipamento", equipamento);
        model.addAttribute("checklist", equipamento.checklist());
        return "servicos/form";
    }
}
