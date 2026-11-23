package br.com.climatrack.domain.model;

import br.com.climatrack.domain.exception.NegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServicoTest {

    private final Tecnico tecnico = Tecnico.novo("Carlos", "carlos@climatrack.com", "hash");

    private Equipamento equipamento() {
        var cliente = Cliente.novo("Maria", "11999998888", "Rua A", tecnico);
        var equipamento = new Split();
        cliente.adicionarEquipamento(equipamento);
        equipamento.atualizarDados("LG", "Dual", 12000, "Sala",
                LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 1));
        return equipamento;
    }

    @Test
    void finalizarMarcaChecklistCalculaGarantiaEReiniciaCiclo() {
        var equipamento = equipamento();
        var data = LocalDate.of(2026, 2, 1);

        var servico = Servico.registrar(equipamento, tecnico, data, new BigDecimal("250.00"),
                Set.of("Limpar filtros de ar", "Higienizar evaporadora"), "Tudo em ordem", 90);

        assertThat(servico.getItensChecklist()).hasSize(5);
        assertThat(servico.quantidadeItensExecutados()).isEqualTo(2);
        assertThat(servico.getGarantia().getInicio()).isEqualTo(data);
        assertThat(servico.getGarantia().getFim()).isEqualTo(data.plusDays(90));
        assertThat(equipamento.getUltimaManutencao()).isEqualTo(data);
        assertThat(equipamento.proximaManutencao()).isEqualTo(data.plusMonths(6));
        assertThat(servico.getValor()).isEqualByComparingTo("250.00");
    }

    @Test
    void garantiaVigenteAteOUltimoDiaInclusive() {
        var servico = Servico.registrar(equipamento(), tecnico, LocalDate.of(2026, 1, 1),
                BigDecimal.TEN, Set.of(), null, 90);
        var fim = LocalDate.of(2026, 4, 1); // 01/01 + 90 dias

        assertThat(servico.getGarantia().getFim()).isEqualTo(fim);
        assertThat(servico.garantiaVigenteEm(fim)).isTrue();
        assertThat(servico.garantiaVigenteEm(fim.plusDays(1))).isFalse();
    }

    @Test
    void valorNegativoEhRejeitado() {
        assertThatThrownBy(() -> Servico.registrar(equipamento(), tecnico, LocalDate.of(2026, 1, 1),
                new BigDecimal("-1"), Set.of(), null, 90))
                .isInstanceOf(NegocioException.class);
    }

    @Test
    void garantiaComPrazoInvalidoEhRejeitada() {
        assertThatThrownBy(() -> Garantia.aPartirDe(LocalDate.of(2026, 1, 1), 0))
                .isInstanceOf(NegocioException.class);
    }
}
