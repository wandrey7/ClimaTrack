package br.com.climatrack.application.port.in;

import br.com.climatrack.domain.model.Equipamento;

import java.time.LocalDate;
import java.util.List;

public interface ConsultarFilaContatoUseCase {

    /**
     * Equipamentos vencidos e a vencer dentro da janela, do mais urgente para o menos urgente.
     * Quando janelaDias for nulo, usa o valor configurado em app.fila.janela-dias.
     */
    List<ItemFilaContato> consultar(Long tecnicoId, LocalDate hoje, Integer janelaDias);

    record ItemFilaContato(Equipamento equipamento, long diasParaVencer, boolean vencido) {
    }
}
