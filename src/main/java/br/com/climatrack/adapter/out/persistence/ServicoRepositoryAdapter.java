package br.com.climatrack.adapter.out.persistence;

import br.com.climatrack.adapter.out.persistence.repository.ServicoRepository;
import br.com.climatrack.application.port.out.ServicoRepositoryPort;
import br.com.climatrack.domain.model.Servico;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class ServicoRepositoryAdapter implements ServicoRepositoryPort {

    private final ServicoRepository repository;

    public ServicoRepositoryAdapter(ServicoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Servico salvar(Servico servico) {
        return repository.save(servico);
    }

    @Override
    public List<Servico> listarPorTecnico(Long tecnicoId) {
        return repository.findAllByTecnicoIdOrderByDataServicoDescIdDesc(tecnicoId);
    }

    @Override
    public List<Servico> listarPorCliente(Long clienteId, Long tecnicoId) {
        return repository.findAllByEquipamentoClienteIdAndTecnicoIdOrderByDataServicoDescIdDesc(clienteId, tecnicoId);
    }

    @Override
    public List<Servico> listarPorEquipamento(Long equipamentoId, Long tecnicoId) {
        return repository.findAllByEquipamentoIdAndTecnicoIdOrderByDataServicoDescIdDesc(equipamentoId, tecnicoId);
    }

    @Override
    public boolean existePorEquipamento(Long equipamentoId) {
        return repository.existsByEquipamentoId(equipamentoId);
    }

    @Override
    public long contarNoPeriodo(Long tecnicoId, LocalDate inicio, LocalDate fim) {
        return repository.countByTecnicoIdAndDataServicoBetween(tecnicoId, inicio, fim);
    }
}
