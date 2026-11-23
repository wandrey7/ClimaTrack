package br.com.climatrack.domain.exception;

/**
 * Registro inexistente ou que nao pertence ao tecnico autenticado.
 * A camada web responde 404 para nao revelar a existencia do dado.
 */
public class RecursoNaoEncontradoException extends NegocioException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
