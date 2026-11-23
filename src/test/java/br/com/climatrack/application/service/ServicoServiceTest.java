package br.com.climatrack.application.service;

import br.com.climatrack.application.port.in.FinalizarServicoUseCase.NovoServico;
import br.com.climatrack.application.port.out.EquipamentoRepositoryPort;
import br.com.climatrack.application.port.out.ServicoRepositoryPort;
import br.com.climatrack.application.port.out.TecnicoRepositoryPort;
import br.com.climatrack.domain.exception.RecursoNaoEncontradoException;
import br.com.climatrack.domain.model.Cliente;
import br.com.climatrack.domain.model.Equipamento;
import br.com.climatrack.domain.model.Servico;
import br.com.climatrack.domain.model.Split;
import br.com.climatrack.domain.model.Tecnico;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Teste de servico de aplicacao com fakes das portas de saida: sem Spring, sem banco.
 */
class ServicoServiceTest {

    private static final Long TECNICO_ID = 1L;
    private static final LocalDate HOJE = LocalDate.of(2026, 6, 15);

    private final Tecnico tecnico = Tecnico.novo("Carlos", "carlos@climatrack.com", "hash");
    private final Equipamento equipamento = equipamento();
    private final ServicoFake servicos = new ServicoFake();
    private final EquipamentoFake equipamentos = new EquipamentoFake(equipamento);
    private final TecnicoFake tecnicos = new TecnicoFake(tecnico);

    private final ServicoService service = new ServicoService(servicos, equipamentos, tecnicos,
            Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneId.of("America/Sao_Paulo")), 90);

    @Test
    void finalizarCriaHistoricoComGarantiaEReiniciaCiclo() {
        var id = service.finalizar(new NovoServico(equipamento.getId(), new BigDecimal("300.00"),
                "Serviço concluído", Set.of("Limpar filtros de ar")), TECNICO_ID);

        assertThat(servicos.salvos).hasSize(1);
        var servico = servicos.salvos.get(0);
        assertThat(id).isNull();
        assertThat(servico.getGarantia().getInicio()).isEqualTo(HOJE);
        assertThat(servico.getGarantia().getFim()).isEqualTo(HOJE.plusDays(90));
        assertThat(servico.quantidadeItensExecutados()).isEqualTo(1);
        assertThat(equipamento.getUltimaManutencao()).isEqualTo(HOJE);
        assertThat(equipamento.proximaManutencao()).isEqualTo(HOJE.plusMonths(6));
        assertThat(equipamentos.salvos).containsExactly(equipamento);
    }

    @Test
    void tecnicoNaoFinalizaServicoDeEquipamentoDeOutroTecnico() {
        assertThatThrownBy(() -> service.finalizar(new NovoServico(equipamento.getId(), BigDecimal.TEN,
                null, Set.of()), 2L))
                .isInstanceOf(RecursoNaoEncontradoException.class);

        assertThat(servicos.salvos).isEmpty();
        assertThat(equipamento.getUltimaManutencao()).isNull();
    }

    private Equipamento equipamento() {
        var cliente = Cliente.novo("Maria", "11999998888", "Rua A", tecnico);
        var split = new Split();
        cliente.adicionarEquipamento(split);
        split.atualizarDados("LG", "Dual", 12000, "Sala", LocalDate.of(2025, 1, 10), HOJE);
        return split;
    }

    private static class ServicoFake implements ServicoRepositoryPort {
        private final List<Servico> salvos = new ArrayList<>();

        @Override
        public Servico salvar(Servico servico) {
            salvos.add(servico);
            return servico;
        }

        @Override
        public List<Servico> listarPorTecnico(Long tecnicoId) {
            return salvos;
        }

        @Override
        public List<Servico> listarPorCliente(Long clienteId, Long tecnicoId) {
            return salvos;
        }

        @Override
        public List<Servico> listarPorEquipamento(Long equipamentoId, Long tecnicoId) {
            return salvos;
        }

        @Override
        public boolean existePorEquipamento(Long equipamentoId) {
            return false;
        }

        @Override
        public long contarNoPeriodo(Long tecnicoId, LocalDate inicio, LocalDate fim) {
            return salvos.size();
        }
    }

    private static class EquipamentoFake implements EquipamentoRepositoryPort {
        private final Equipamento equipamento;
        private final List<Equipamento> salvos = new ArrayList<>();

        private EquipamentoFake(Equipamento equipamento) {
            this.equipamento = equipamento;
        }

        @Override
        public Optional<Equipamento> buscarPorIdETecnico(Long equipamentoId, Long tecnicoId) {
            return TECNICO_ID.equals(tecnicoId) ? Optional.of(equipamento) : Optional.empty();
        }

        @Override
        public Equipamento salvar(Equipamento equipamento) {
            salvos.add(equipamento);
            return equipamento;
        }

        @Override
        public List<Equipamento> listarPorTecnico(Long tecnicoId) {
            return List.of(equipamento);
        }

        @Override
        public List<Equipamento> listarPorCliente(Long clienteId, Long tecnicoId) {
            return List.of(equipamento);
        }

        @Override
        public void remover(Equipamento equipamento) {
        }
    }

    private static class TecnicoFake implements TecnicoRepositoryPort {
        private final Tecnico tecnico;

        private TecnicoFake(Tecnico tecnico) {
            this.tecnico = tecnico;
        }

        @Override
        public Tecnico salvar(Tecnico tecnico) {
            return tecnico;
        }

        @Override
        public Optional<Tecnico> buscarPorId(Long id) {
            return TECNICO_ID.equals(id) ? Optional.of(tecnico) : Optional.empty();
        }

        @Override
        public Optional<Tecnico> buscarPorEmail(String email) {
            return Optional.of(tecnico);
        }

        @Override
        public boolean existePorEmail(String email) {
            return true;
        }
    }
}
