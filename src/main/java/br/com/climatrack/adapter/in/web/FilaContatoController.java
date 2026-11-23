package br.com.climatrack.adapter.in.web;

import br.com.climatrack.application.port.in.ConsultarFilaContatoUseCase;
import br.com.climatrack.application.port.in.ConsultarFilaContatoUseCase.ItemFilaContato;
import br.com.climatrack.domain.model.Equipamento;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Controller
public class FilaContatoController {

    private final ConsultarFilaContatoUseCase consultarFila;
    private final int janelaPadrao;

    public FilaContatoController(ConsultarFilaContatoUseCase consultarFila,
                                 @Value("${app.fila.janela-dias:15}") int janelaPadrao) {
        this.consultarFila = consultarFila;
        this.janelaPadrao = janelaPadrao;
    }

    @GetMapping("/hoje")
    public String hoje(@RequestParam(required = false) Integer dias,
                       @ModelAttribute("hoje") LocalDate hoje,
                       @AuthenticationPrincipal TecnicoPrincipal tecnico,
                       Model model) {
        var itens = consultarFila.consultar(tecnico.id(), hoje, dias).stream()
                .map(item -> new ItemFilaNaTela(item.equipamento(), item.diasParaVencer(), item.vencido(),
                        linkWhatsapp(item, tecnico.nome())))
                .toList();
        model.addAttribute("titulo", "Hoje");
        model.addAttribute("janela", dias != null ? dias : janelaPadrao);
        model.addAttribute("itens", itens);
        model.addAttribute("quantidadeVencidas", itens.stream().filter(ItemFilaNaTela::vencido).count());
        model.addAttribute("quantidadeAVencer", itens.stream().filter(item -> !item.vencido()).count());
        return "fila";
    }

    private String linkWhatsapp(ItemFilaContato item, String nomeTecnico) {
        var mensagem = item.equipamento().mensagemContato(nomeTecnico);
        return "https://wa.me/" + item.equipamento().getCliente().telefoneParaWhatsapp()
                + "?text=" + URLEncoder.encode(mensagem, StandardCharsets.UTF_8);
    }

    public record ItemFilaNaTela(Equipamento equipamento, long diasParaVencer, boolean vencido, String linkWhatsapp) {
    }
}
