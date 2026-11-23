package br.com.climatrack.adapter.out.persistence.repository;

import br.com.climatrack.domain.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findAllByTecnicoIdOrderByNome(Long tecnicoId);

    Optional<Cliente> findByIdAndTecnicoId(Long id, Long tecnicoId);
}
