package br.com.climatrack.adapter.out.persistence;

import br.com.climatrack.adapter.out.persistence.repository.ClienteRepository;
import br.com.climatrack.application.port.out.ClienteRepositoryPort;
import br.com.climatrack.domain.model.Cliente;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ClienteRepositoryAdapter implements ClienteRepositoryPort {

    private final ClienteRepository repository;

    public ClienteRepositoryAdapter(ClienteRepository repository) {
        this.repository = repository;
    }

    @Override
    public Cliente salvar(Cliente cliente) {
        return repository.save(cliente);
    }

    @Override
    public Optional<Cliente> buscarPorIdETecnico(Long clienteId, Long tecnicoId) {
        return repository.findByIdAndTecnicoId(clienteId, tecnicoId);
    }

    @Override
    public List<Cliente> listarPorTecnico(Long tecnicoId) {
        return repository.findAllByTecnicoIdOrderByNome(tecnicoId);
    }

    @Override
    public void remover(Cliente cliente) {
        repository.delete(cliente);
    }
}
