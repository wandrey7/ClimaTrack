package br.com.climatrack.domain.exception;

/**
 * Violacao de regra de negocio. A mensagem e exibida para o usuario.
 */
public class NegocioException extends RuntimeException {

    public NegocioException(String mensagem) {
        super(mensagem);
    }
}
