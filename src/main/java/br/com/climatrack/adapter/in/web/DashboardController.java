package br.com.climatrack.adapter.in.web;

import br.com.climatrack.application.port.in.ConsultarFilaContatoUseCase;
import br.com.climatrack.application.port.in.ConsultarFilaContatoUseCase.ItemFilaContato;
import br.com.climatrack.application.port.in.ConsultarHistoricoUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.time.YearMonth;

@Controller
public class DashboardController {

    private final ConsultarFilaContatoUseCase consultarFila;
    private final ConsultarHistoricoUseCase consultarHistorico;
    private final int janelaPadrao;

    public DashboardController(ConsultarFilaContatoUseCase consultarFila,
                               ConsultarHistoricoUseCase consultarHistorico,
                               @Value("${app.fila.janela-dias:15}") int janelaPadrao) {
        this.consultarFila = consultarFila;
        this.consultarHistorico = consultarHistorico;
        this.janelaPadrao = janelaPadrao;
    }

    @GetMapping("/")
    public String inicio(@AuthenticationPrincipal TecnicoPrincipal tecnico,
                         @ModelAttribute("hoje") LocalDate hoje, Model model) {
        var fila = consultarFila.consultar(tecnico.id(), hoje, null);
        var vencidas = fila.stream().filter(ItemFilaContato::vencido).count();

        model.addAttribute("titulo", "Início");
        model.addAttribute("vencidas", vencidas);
        model.addAttribute("aVencer", fila.size() - vencidas);
        model.addAttribute("servicosNoMes", consultarHistorico.contarNoMes(tecnico.id(), YearMonth.from(hoje)));
        model.addAttribute("janela", janelaPadrao);
        model.addAttribute("proximos", fila.stream().limit(5).toList());
        return "index";
    }
}
