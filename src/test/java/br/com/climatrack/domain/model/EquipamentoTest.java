package br.com.climatrack.domain.model;

import br.com.climatrack.domain.exception.NegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.time.Period;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes puros do dominio: sem Spring, sem banco.
 * Cobrem as tres subclasses de Equipamento (heranca/polimorfismo) e os
 * calculos encapsulados (proximaManutencao, estaVencido, diasParaVencer).
 */
class EquipamentoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 6, 15);
    private static final LocalDate INSTALACAO = LocalDate.of(2025, 12, 15);

    static Stream<Arguments> tipos() {
        return Stream.of(
                Arguments.of((Supplier<Equipamento>) Split::new, 6, TipoEquipamento.SPLIT, 5),
                Arguments.of((Supplier<Equipamento>) Cassete::new, 4, TipoEquipamento.CASSETE, 5),
                Arguments.of((Supplier<Equipamento>) PisoTeto::new, 3, TipoEquipamento.PISO_TETO, 5));
    }

    private Equipamento equipamento(Supplier<Equipamento> fabrica, LocalDate instalacao) {
        var cliente = Cliente.novo("Maria Souza", "(11) 99999-8888", "Rua das Flores, 10",
                Tecnico.novo("Carlos", "carlos@climatrack.com", "hash"));
        var equipamento = fabrica.get();
        cliente.adicionarEquipamento(equipamento);
        equipamento.atualizarDados("LG", "Dual Inverter", 12000, "Sala", instalacao, HOJE);
        return equipamento;
    }

    @ParameterizedTest(name = "{1} meses, tipo {2}, {3} itens no checklist")
    @MethodSource("tipos")
    void cadaSubclasseDefinePeriodicidadeTipoEChecklist(Supplier<Equipamento> fabrica,
                                                         int meses, TipoEquipamento tipo, int itens) {
        var equipamento = equipamento(fabrica, INSTALACAO);

        assertThat(equipamento.periodicidade()).isEqualTo(Period.ofMonths(meses));
        assertThat(equipamento.tipo()).isEqualTo(tipo);
        assertThat(equipamento.checklist()).hasSize(itens)
                .allMatch(item -> !item.isExecutado() && !item.getDescricao().isBlank());
    }

    @ParameterizedTest
    @MethodSource("tipos")
    void semManutencaoAnteriorOCicloComecaNaInstalacao(Supplier<Equipamento> fabrica, int meses) {
        var equipamento = equipamento(fabrica, INSTALACAO);

        assertThat(equipamento.getUltimaManutencao()).isNull();
        assertThat(equipamento.baseDoCiclo()).isEqualTo(INSTALACAO);
        assertThat(equipamento.proximaManutencao()).isEqualTo(INSTALACAO.plusMonths(meses));
    }

    @ParameterizedTest
    @MethodSource("tipos")
    void comManutencaoAnteriorOCicloComecaNaManutencao(Supplier<Equipamento> fabrica, int meses) {
        var equipamento = equipamento(fabrica, INSTALACAO);
        var ultima = LocalDate.of(2026, 3, 1);

        equipamento.registrarManutencao(ultima);

        assertThat(equipamento.baseDoCiclo()).isEqualTo(ultima);
        assertThat(equipamento.proximaManutencao()).isEqualTo(ultima.plusMonths(meses));
    }

    @Test
    void vencimentoConsideraQueHojeJaEstaVencido() {
        var equipamento = equipamento(Split::new, LocalDate.of(2026, 1, 10));
        // Split: proxima manutencao em 2026-07-10

        assertThat(equipamento.estaVencido(LocalDate.of(2026, 7, 9))).isFalse();
        assertThat(equipamento.estaVencido(LocalDate.of(2026, 7, 10))).isTrue();
        assertThat(equipamento.estaVencido(LocalDate.of(2026, 7, 11))).isTrue();
    }

    @Test
    void diasParaVencerEhNegativoQuandoAtrasado() {
        var equipamento = equipamento(Split::new, LocalDate.of(2026, 1, 10));
        // proxima manutencao: 2026-07-10

        assertThat(equipamento.diasParaVencer(LocalDate.of(2026, 7, 9))).isEqualTo(1);
        assertThat(equipamento.diasParaVencer(LocalDate.of(2026, 7, 10))).isZero();
        assertThat(equipamento.diasParaVencer(LocalDate.of(2026, 7, 12))).isEqualTo(-2);
    }

    @Test
    void fimDoMesSegueRegraDoJavaTime() {
        // 31/08 + 6 meses nao existe em fevereiro: Java ajusta para o ultimo dia
        var equipamento = equipamento(Split::new, LocalDate.of(2025, 8, 31));

        assertThat(equipamento.proximaManutencao()).isEqualTo(LocalDate.of(2026, 2, 28));
    }

    @Test
    void servicoAnteriorAInstalacaoEhRejeitado() {
        var equipamento = equipamento(Split::new, INSTALACAO);

        assertThatThrownBy(() -> equipamento.registrarManutencao(INSTALACAO.minusDays(1)))
                .isInstanceOf(NegocioException.class);
    }

    @Test
    void instalacaoNoFuturoEhRejeitada() {
        var equipamento = new Split();
        var cliente = Cliente.novo("Maria", "11999998888", "Rua A", Tecnico.novo("C", "c@x", "h"));
        cliente.adicionarEquipamento(equipamento);

        assertThatThrownBy(() -> equipamento.atualizarDados("LG", "S4", 9000, "Quarto",
                HOJE.plusDays(1), HOJE))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("futuro");
    }

    @Test
    void mensagemDeContatoCitaClienteEEquipamento() {
        var equipamento = equipamento(Cassete::new, INSTALACAO);

        var mensagem = equipamento.mensagemContato("Carlos");

        assertThat(mensagem).contains("Maria Souza", "Cassete", "LG", "Dual Inverter");
    }
}
