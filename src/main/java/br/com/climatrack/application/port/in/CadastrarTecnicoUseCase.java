package br.com.climatrack.application.port.in;

public interface CadastrarTecnicoUseCase {

    Long cadastrar(String nome, String email, String senha);
}
