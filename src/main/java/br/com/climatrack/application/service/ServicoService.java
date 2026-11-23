package br.com.climatrack.application.service;

import br.com.climatrack.application.port.in.ConsultarHistoricoUseCase;
import br.com.climatrack.application.port.in.FinalizarServicoUseCase;
import br.com.climatrack.application.port.out.EquipamentoRepositoryPort;
import br.com.climatrack.application.port.out.ServicoRepositoryPort;
import br.com.climatrack.application.port.out.TecnicoRepositoryPort;
import br.com.climatrack.domain.exception.RecursoNaoEncontradoException;
import br.com.climatrack.domain.model.Servico;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional
public class ServicoService implements FinalizarServicoUseCase, ConsultarHistoricoUseCase {

    private final ServicoRepositoryPort servicos;
    private final EquipamentoRepositoryPort equipamentos;
    private final TecnicoRepositoryPort tecnicos;
    private final Clock clock;
    private final int garantiaDias;

    public ServicoService(ServicoRepositoryPort servicos, EquipamentoRepositoryPort equipamentos,
                          TecnicoRepositoryPort tecnicos, Clock clock,
                          @Value("${app.garantia.dias:90}") int garantiaDias) {
        this.servicos = servicos;
        this.equipamentos = equipamentos;
        this.tecnicos = tecnicos;
        this.clock = clock;
        this.garantiaDias = garantiaDias;
    }

    @Override
    public Long finalizar(NovoServico dados, Long tecnicoId) {
        var equipamento = equipamentos.buscarPorIdETecnico(dados.equipamentoId(), tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Equipamento não encontrado."));
        var tecnico = tecnicos.buscarPorId(tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Técnico não encontrado."));

        // O dominio calcula garantia, marca o checklist e reinicia o ciclo do equipamento.
        var servico = Servico.registrar(equipamento, tecnico, LocalDate.now(clock),
                dados.valor(), dados.itensExecutados(), dados.observacoes(), garantiaDias);

        equipamentos.salvar(equipamento);
        return servicos.salvar(servico).getId();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Servico> porTecnico(Long tecnicoId) {
        return servicos.listarPorTecnico(tecnicoId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Servico> porCliente(Long clienteId, Long tecnicoId) {
        return servicos.listarPorCliente(clienteId, tecnicoId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Servico> porEquipamento(Long equipamentoId, Long tecnicoId) {
        return servicos.listarPorEquipamento(equipamentoId, tecnicoId);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarNoMes(Long tecnicoId, YearMonth mes) {
        return servicos.contarNoPeriodo(tecnicoId, mes.atDay(1), mes.atEndOfMonth());
    }
}
