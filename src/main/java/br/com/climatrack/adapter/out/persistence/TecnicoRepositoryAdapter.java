package br.com.climatrack.adapter.out.persistence;

import br.com.climatrack.adapter.out.persistence.repository.TecnicoRepository;
import br.com.climatrack.application.port.out.TecnicoRepositoryPort;
import br.com.climatrack.domain.model.Tecnico;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class TecnicoRepositoryAdapter implements TecnicoRepositoryPort {

    private final TecnicoRepository repository;

    public TecnicoRepositoryAdapter(TecnicoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Tecnico salvar(Tecnico tecnico) {
        return repository.save(tecnico);
    }

    @Override
    public Optional<Tecnico> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Tecnico> buscarPorEmail(String email) {
        return repository.findByEmailIgnoreCase(email);
    }

    @Override
    public boolean existePorEmail(String email) {
        return repository.existsByEmailIgnoreCase(email);
    }
}
