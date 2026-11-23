package br.com.climatrack.application.port.out;

import br.com.climatrack.domain.model.Equipamento;

import java.util.List;
import java.util.Optional;

public interface EquipamentoRepositoryPort {

    Equipamento salvar(Equipamento equipamento);

    Optional<Equipamento> buscarPorIdETecnico(Long equipamentoId, Long tecnicoId);

    List<Equipamento> listarPorTecnico(Long tecnicoId);

    List<Equipamento> listarPorCliente(Long clienteId, Long tecnicoId);

    void remover(Equipamento equipamento);
}
