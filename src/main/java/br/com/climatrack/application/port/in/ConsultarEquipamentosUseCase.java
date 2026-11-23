package br.com.climatrack.application.port.in;

import br.com.climatrack.domain.model.Equipamento;

import java.util.List;

public interface ConsultarEquipamentosUseCase {

    Equipamento buscar(Long equipamentoId, Long tecnicoId);

    List<Equipamento> listarPorCliente(Long clienteId, Long tecnicoId);
}
