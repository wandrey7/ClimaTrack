package br.com.climatrack.application.port.out;

import br.com.climatrack.domain.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteRepositoryPort {

    Cliente salvar(Cliente cliente);

    Optional<Cliente> buscarPorIdETecnico(Long clienteId, Long tecnicoId);

    List<Cliente> listarPorTecnico(Long tecnicoId);

    void remover(Cliente cliente);
}
