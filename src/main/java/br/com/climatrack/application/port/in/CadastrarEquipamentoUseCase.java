package br.com.climatrack.application.port.in;

import java.time.LocalDate;

public interface CadastrarEquipamentoUseCase {

    Long cadastrar(NovoEquipamento dados, Long tecnicoId);

    void atualizar(Long equipamentoId, NovoEquipamento dados, Long tecnicoId);

    void excluir(Long equipamentoId, Long tecnicoId);

    record NovoEquipamento(Long clienteId, String tipo, String marca, String modelo, Integer btus,
                           String localInstalacao, LocalDate dataInstalacao) {
    }
}
