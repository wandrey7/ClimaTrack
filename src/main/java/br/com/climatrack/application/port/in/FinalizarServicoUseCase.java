package br.com.climatrack.application.port.in;

import java.math.BigDecimal;
import java.util.Set;

public interface FinalizarServicoUseCase {

    Long finalizar(NovoServico dados, Long tecnicoId);

    record NovoServico(Long equipamentoId, BigDecimal valor, String observacoes, Set<String> itensExecutados) {
    }
}
