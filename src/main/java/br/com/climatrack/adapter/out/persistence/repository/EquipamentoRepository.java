package br.com.climatrack.adapter.out.persistence.repository;

import br.com.climatrack.domain.model.Equipamento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    @EntityGraph(attributePaths = "cliente")
    List<Equipamento> findAllByClienteTecnicoIdOrderByDataInstalacao(Long tecnicoId);

    @EntityGraph(attributePaths = "cliente")
    List<Equipamento> findAllByClienteIdAndClienteTecnicoIdOrderByDataInstalacao(Long clienteId, Long tecnicoId);

    @EntityGraph(attributePaths = "cliente")
    Optional<Equipamento> findByIdAndClienteTecnicoId(Long id, Long tecnicoId);
}
