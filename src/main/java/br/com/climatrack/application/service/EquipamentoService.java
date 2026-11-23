package br.com.climatrack.application.service;

import br.com.climatrack.application.port.in.CadastrarEquipamentoUseCase;
import br.com.climatrack.application.port.in.ConsultarEquipamentosUseCase;
import br.com.climatrack.application.port.out.ClienteRepositoryPort;
import br.com.climatrack.application.port.out.EquipamentoRepositoryPort;
import br.com.climatrack.application.port.out.ServicoRepositoryPort;
import br.com.climatrack.domain.exception.NegocioException;
import br.com.climatrack.domain.exception.RecursoNaoEncontradoException;
import br.com.climatrack.domain.model.Equipamento;
import br.com.climatrack.domain.model.TipoEquipamento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class EquipamentoService implements CadastrarEquipamentoUseCase, ConsultarEquipamentosUseCase {

    private final EquipamentoRepositoryPort equipamentos;
    private final ClienteRepositoryPort clientes;
    private final ServicoRepositoryPort servicos;
    private final Clock clock;

    public EquipamentoService(EquipamentoRepositoryPort equipamentos, ClienteRepositoryPort clientes,
                              ServicoRepositoryPort servicos, Clock clock) {
        this.equipamentos = equipamentos;
        this.clientes = clientes;
        this.servicos = servicos;
        this.clock = clock;
    }

    @Override
    public Long cadastrar(NovoEquipamento dados, Long tecnicoId) {
        var cliente = clientes.buscarPorIdETecnico(dados.clienteId(), tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
        // O tipo escolhido na tela cria a subclasse correta, sem if/switch.
        var equipamento = TipoEquipamento.doCodigo(dados.tipo()).novoEquipamento();
        equipamento.atualizarDados(dados.marca(), dados.modelo(), dados.btus(), dados.localInstalacao(),
                dados.dataInstalacao(), LocalDate.now(clock));
        cliente.adicionarEquipamento(equipamento);
        return equipamentos.salvar(equipamento).getId();
    }

    @Override
    public void atualizar(Long equipamentoId, NovoEquipamento dados, Long tecnicoId) {
        var equipamento = equipamentos.buscarPorIdETecnico(equipamentoId, tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Equipamento não encontrado."));
        equipamento.atualizarDados(dados.marca(), dados.modelo(), dados.btus(), dados.localInstalacao(),
                dados.dataInstalacao(), LocalDate.now(clock));
        equipamentos.salvar(equipamento);
    }

    @Override
    public void excluir(Long equipamentoId, Long tecnicoId) {
        var equipamento = equipamentos.buscarPorIdETecnico(equipamentoId, tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Equipamento não encontrado."));
        if (servicos.existePorEquipamento(equipamentoId)) {
            throw new NegocioException("Equipamento com histórico de serviços não pode ser excluído.");
        }
        equipamentos.remover(equipamento);
    }

    @Override
    @Transactional(readOnly = true)
    public Equipamento buscar(Long equipamentoId, Long tecnicoId) {
        return equipamentos.buscarPorIdETecnico(equipamentoId, tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Equipamento não encontrado."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipamento> listarPorCliente(Long clienteId, Long tecnicoId) {
        return equipamentos.listarPorCliente(clienteId, tecnicoId);
    }
}
