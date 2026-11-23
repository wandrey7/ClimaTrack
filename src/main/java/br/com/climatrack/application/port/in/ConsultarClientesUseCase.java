package br.com.climatrack.application.port.in;

import br.com.climatrack.domain.model.Cliente;

import java.util.List;

public interface ConsultarClientesUseCase {

    List<Cliente> listar(Long tecnicoId);

    Cliente buscar(Long clienteId, Long tecnicoId);
}
