package br.com.climatrack.adapter.out.persistence;

import br.com.climatrack.adapter.out.persistence.repository.EquipamentoRepository;
import br.com.climatrack.application.port.out.EquipamentoRepositoryPort;
import br.com.climatrack.domain.model.Equipamento;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class EquipamentoRepositoryAdapter implements EquipamentoRepositoryPort {

    private final EquipamentoRepository repository;

    public EquipamentoRepositoryAdapter(EquipamentoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Equipamento salvar(Equipamento equipamento) {
        return repository.save(equipamento);
    }

    @Override
    public Optional<Equipamento> buscarPorIdETecnico(Long equipamentoId, Long tecnicoId) {
        return repository.findByIdAndClienteTecnicoId(equipamentoId, tecnicoId);
    }

    @Override
    public List<Equipamento> listarPorTecnico(Long tecnicoId) {
        return repository.findAllByClienteTecnicoIdOrderByDataInstalacao(tecnicoId);
    }

    @Override
    public List<Equipamento> listarPorCliente(Long clienteId, Long tecnicoId) {
        return repository.findAllByClienteIdAndClienteTecnicoIdOrderByDataInstalacao(clienteId, tecnicoId);
    }

    @Override
    public void remover(Equipamento equipamento) {
        repository.delete(equipamento);
    }
}
