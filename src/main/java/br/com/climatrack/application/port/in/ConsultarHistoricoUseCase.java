package br.com.climatrack.application.port.in;

import br.com.climatrack.domain.model.Servico;

import java.time.YearMonth;
import java.util.List;

public interface ConsultarHistoricoUseCase {

    List<Servico> porTecnico(Long tecnicoId);

    List<Servico> porCliente(Long clienteId, Long tecnicoId);

    List<Servico> porEquipamento(Long equipamentoId, Long tecnicoId);

    long contarNoMes(Long tecnicoId, YearMonth mes);
}
