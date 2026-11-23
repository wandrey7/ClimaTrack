package br.com.climatrack.adapter.in.web;

import br.com.climatrack.domain.exception.NegocioException;
import br.com.climatrack.domain.exception.RecursoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Converte excecoes de negocio em paginas amigaveis.
 * Acesso a dado de outro tecnico vira 404 (nao revela que o registro existe).
 */
@ControllerAdvice
public class ErrosWeb {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String naoEncontrado(RecursoNaoEncontradoException excecao, Model model) {
        model.addAttribute("titulo", "Não encontrado");
        model.addAttribute("mensagem", excecao.getMessage());
        return "error/404";
    }

    @ExceptionHandler(NegocioException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String regraDeNegocio(NegocioException excecao, Model model) {
        model.addAttribute("titulo", "Não foi possível concluir");
        model.addAttribute("mensagem", excecao.getMessage());
        return "error/erro";
    }
}
