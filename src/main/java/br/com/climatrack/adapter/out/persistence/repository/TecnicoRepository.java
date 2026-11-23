package br.com.climatrack.adapter.out.persistence.repository;

import br.com.climatrack.domain.model.Tecnico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TecnicoRepository extends JpaRepository<Tecnico, Long> {

    Optional<Tecnico> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
