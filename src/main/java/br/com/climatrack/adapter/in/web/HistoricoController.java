package br.com.climatrack.adapter.in.web;

import br.com.climatrack.application.port.in.ConsultarClientesUseCase;
import br.com.climatrack.application.port.in.ConsultarEquipamentosUseCase;
import br.com.climatrack.application.port.in.ConsultarHistoricoUseCase;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class HistoricoController {

    private final ConsultarHistoricoUseCase consultarHistorico;
    private final ConsultarClientesUseCase consultarClientes;
    private final ConsultarEquipamentosUseCase consultarEquipamentos;

    public HistoricoController(ConsultarHistoricoUseCase consultarHistorico,
                               ConsultarClientesUseCase consultarClientes,
                               ConsultarEquipamentosUseCase consultarEquipamentos) {
        this.consultarHistorico = consultarHistorico;
        this.consultarClientes = consultarClientes;
        this.consultarEquipamentos = consultarEquipamentos;
    }

    @GetMapping("/historico")
    public String todos(@AuthenticationPrincipal TecnicoPrincipal tecnico, Model model) {
        model.addAttribute("titulo", "Histórico");
        model.addAttribute("servicos", consultarHistorico.porTecnico(tecnico.id()));
        return "historico";
    }

    @GetMapping("/clientes/{clienteId}/historico")
    public String porCliente(@PathVariable Long clienteId, @AuthenticationPrincipal TecnicoPrincipal tecnico,
                             Model model) {
        var cliente = consultarClientes.buscar(clienteId, tecnico.id());
        model.addAttribute("titulo", "Histórico de " + cliente.getNome());
        model.addAttribute("cliente", cliente);
        model.addAttribute("servicos", consultarHistorico.porCliente(clienteId, tecnico.id()));
        return "historico";
    }

    @GetMapping("/equipamentos/{equipamentoId}/historico")
    public String porEquipamento(@PathVariable Long equipamentoId, @AuthenticationPrincipal TecnicoPrincipal tecnico,
                                 Model model) {
        var equipamento = consultarEquipamentos.buscar(equipamentoId, tecnico.id());
        model.addAttribute("titulo", "Histórico de " + equipamento.descricao());
        model.addAttribute("equipamento", equipamento);
        model.addAttribute("servicos", consultarHistorico.porEquipamento(equipamentoId, tecnico.id()));
        return "historico";
    }
}
