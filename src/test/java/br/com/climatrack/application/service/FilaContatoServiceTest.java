package br.com.climatrack.application.service;

import br.com.climatrack.application.port.out.EquipamentoRepositoryPort;
import br.com.climatrack.domain.exception.NegocioException;
import br.com.climatrack.domain.model.Cliente;
import br.com.climatrack.domain.model.Equipamento;
import br.com.climatrack.domain.model.Split;
import br.com.climatrack.domain.model.Tecnico;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FilaContatoServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 6, 15);

    private final Tecnico tecnico = Tecnico.novo("Carlos", "carlos@climatrack.com", "hash");

    @Test
    void filtraPelaJanelaEOrdenaDoMaisUrgenteAoMenosUrgente() {
        var atrasado3 = equipamentoComProximaEm(HOJE.minusDays(3));
        var adiantado2 = equipamentoComProximaEm(HOJE.plusDays(2));
        var distante20 = equipamentoComProximaEm(HOJE.plusDays(20));
        var service = new FilaContatoService(new EquipamentoFake(List.of(adiantado2, distante20, atrasado3)), 15);

        var fila = service.consultar(1L, HOJE, null);

        assertThat(fila).hasSize(2);
        assertThat(fila.get(0).diasParaVencer()).isEqualTo(-3);
        assertThat(fila.get(0).vencido()).isTrue();
        assertThat(fila.get(1).diasParaVencer()).isEqualTo(2);
        assertThat(fila.get(1).vencido()).isFalse();
    }

    @Test
    void janelaInformadaSobrepoeOPadrao() {
        var equipamento = equipamentoComProximaEm(HOJE.plusDays(10));
        var service = new FilaContatoService(new EquipamentoFake(List.of(equipamento)), 15);

        assertThat(service.consultar(1L, HOJE, 5)).isEmpty();
        assertThat(service.consultar(1L, HOJE, 10)).hasSize(1);
    }

    @Test
    void janelaInvalidaEhRejeitada() {
        var service = new FilaContatoService(new EquipamentoFake(List.of()), 15);

        assertThatThrownBy(() -> service.consultar(1L, HOJE, -1))
                .isInstanceOf(NegocioException.class);
    }

    /** Split tem ciclo de 6 meses; ultima manutencao em hoje-6 meses desloca a proxima para a data pedida. */
    private Equipamento equipamentoComProximaEm(LocalDate proxima) {
        var cliente = Cliente.novo("Maria", "11999998888", "Rua A", tecnico);
        var equipamento = new Split();
        cliente.adicionarEquipamento(equipamento);
        equipamento.atualizarDados("LG", "Dual", 12000, "Sala", LocalDate.of(2024, 1, 1), HOJE);
        equipamento.registrarManutencao(proxima.minusMonths(6));
        return equipamento;
    }

    private static class EquipamentoFake implements EquipamentoRepositoryPort {
        private final List<Equipamento> equipamentos;

        private EquipamentoFake(List<Equipamento> equipamentos) {
            this.equipamentos = equipamentos;
        }

        @Override
        public Equipamento salvar(Equipamento equipamento) {
            return equipamento;
        }

        @Override
        public Optional<Equipamento> buscarPorIdETecnico(Long equipamentoId, Long tecnicoId) {
            return equipamentos.stream().findFirst();
        }

        @Override
        public List<Equipamento> listarPorTecnico(Long tecnicoId) {
            return equipamentos;
        }

        @Override
        public List<Equipamento> listarPorCliente(Long clienteId, Long tecnicoId) {
            return equipamentos;
        }

        @Override
        public void remover(Equipamento equipamento) {
        }
    }
}
