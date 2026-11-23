package br.com.climatrack.adapter.out.persistence.repository;

import br.com.climatrack.domain.model.Servico;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ServicoRepository extends JpaRepository<Servico, Long> {

    @EntityGraph(attributePaths = {"equipamento", "equipamento.cliente"})
    List<Servico> findAllByTecnicoIdOrderByDataServicoDescIdDesc(Long tecnicoId);

    @EntityGraph(attributePaths = {"equipamento", "equipamento.cliente"})
    List<Servico> findAllByEquipamentoClienteIdAndTecnicoIdOrderByDataServicoDescIdDesc(Long clienteId, Long tecnicoId);

    @EntityGraph(attributePaths = {"equipamento", "equipamento.cliente"})
    List<Servico> findAllByEquipamentoIdAndTecnicoIdOrderByDataServicoDescIdDesc(Long equipamentoId, Long tecnicoId);

    boolean existsByEquipamentoId(Long equipamentoId);

    long countByTecnicoIdAndDataServicoBetween(Long tecnicoId, LocalDate inicio, LocalDate fim);
}
