package br.com.climatrack.adapter.in.web;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Dados comuns a todas as telas: tecnico logado e a data de hoje.
 */
@ControllerAdvice
public class ModeloGlobal {

    private final Clock clock;

    public ModeloGlobal(Clock clock) {
        this.clock = clock;
    }

    @ModelAttribute("tecnicoLogado")
    public TecnicoPrincipal tecnicoLogado(Authentication autenticacao) {
        if (autenticacao != null && autenticacao.getPrincipal() instanceof TecnicoPrincipal principal) {
            return principal;
        }
        return null;
    }

    @ModelAttribute("hoje")
    public LocalDate hoje() {
        return LocalDate.now(clock);
    }
}
