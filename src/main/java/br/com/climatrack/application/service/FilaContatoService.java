package br.com.climatrack.application.service;

import br.com.climatrack.application.port.in.ConsultarFilaContatoUseCase;
import br.com.climatrack.application.port.out.EquipamentoRepositoryPort;
import br.com.climatrack.domain.exception.NegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class FilaContatoService implements ConsultarFilaContatoUseCase {

    private final EquipamentoRepositoryPort equipamentos;
    private final int janelaPadrao;

    public FilaContatoService(EquipamentoRepositoryPort equipamentos,
                              @Value("${app.fila.janela-dias:15}") int janelaPadrao) {
        this.equipamentos = equipamentos;
        this.janelaPadrao = janelaPadrao;
    }

    @Override
    public List<ItemFilaContato> consultar(Long tecnicoId, LocalDate hoje, Integer janelaDias) {
        var janela = janelaDias != null ? janelaDias : janelaPadrao;
        if (janela < 0 || janela > 365) {
            throw new NegocioException("A janela da fila deve estar entre 0 e 365 dias.");
        }
        return equipamentos.listarPorTecnico(tecnicoId).stream()
                .map(equipamento -> new ItemFilaContato(equipamento,
                        equipamento.diasParaVencer(hoje),
                        equipamento.estaVencido(hoje)))
                .filter(item -> item.diasParaVencer() <= janela)
                .sorted(Comparator.comparingLong(ItemFilaContato::diasParaVencer))
                .toList();
    }
}
