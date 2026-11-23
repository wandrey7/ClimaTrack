package br.com.climatrack.application.port.in;

public interface CadastrarClienteUseCase {

    Long cadastrar(NovoCliente dados, Long tecnicoId);

    void atualizar(Long clienteId, NovoCliente dados, Long tecnicoId);

    void excluir(Long clienteId, Long tecnicoId);

    record NovoCliente(String nome, String telefone, String endereco) {
    }
}
