package br.com.climatrack.application.port.out;

import br.com.climatrack.domain.model.Tecnico;

import java.util.Optional;

public interface TecnicoRepositoryPort {

    Tecnico salvar(Tecnico tecnico);

    Optional<Tecnico> buscarPorId(Long id);

    Optional<Tecnico> buscarPorEmail(String email);

    boolean existePorEmail(String email);
}
