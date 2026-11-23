package br.com.climatrack.application.port.out;

import br.com.climatrack.domain.model.Servico;

import java.time.LocalDate;
import java.util.List;

public interface ServicoRepositoryPort {

    Servico salvar(Servico servico);

    List<Servico> listarPorTecnico(Long tecnicoId);

    List<Servico> listarPorCliente(Long clienteId, Long tecnicoId);

    List<Servico> listarPorEquipamento(Long equipamentoId, Long tecnicoId);

    boolean existePorEquipamento(Long equipamentoId);

    long contarNoPeriodo(Long tecnicoId, LocalDate inicio, LocalDate fim);
}
