package br.com.climatrack.domain.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.Period;
import java.util.List;

@Entity
@DiscriminatorValue("SPLIT")
public class Split extends Equipamento {

    @Override
    public Period periodicidade() {
        return Period.ofMonths(6);
    }

    @Override
    public List<ItemChecklist> checklist() {
        return List.of(
                ItemChecklist.pendente("Limpar filtros de ar"),
                ItemChecklist.pendente("Higienizar evaporadora"),
                ItemChecklist.pendente("Verificar dreno e vazamentos"),
                ItemChecklist.pendente("Conferir pressão do gás"),
                ItemChecklist.pendente("Testar funcionamento geral"));
    }

    @Override
    public TipoEquipamento tipo() {
        return TipoEquipamento.SPLIT;
    }
}
