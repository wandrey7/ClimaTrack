package br.com.climatrack.domain.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.Period;
import java.util.List;

@Entity
@DiscriminatorValue("CASSETE")
public class Cassete extends Equipamento {

    /**
     * Uso tipicamente comercial e mais intenso: ciclo de 4 meses.
     */
    @Override
    public Period periodicidade() {
        return Period.ofMonths(4);
    }

    @Override
    public List<ItemChecklist> checklist() {
        return List.of(
                ItemChecklist.pendente("Limpar filtros de ar"),
                ItemChecklist.pendente("Higienizar gabinete e bandeja"),
                ItemChecklist.pendente("Verificar bomba de dreno"),
                ItemChecklist.pendente("Limpar serpentina"),
                ItemChecklist.pendente("Testar moto-ventilador"));
    }

    @Override
    public TipoEquipamento tipo() {
        return TipoEquipamento.CASSETE;
    }
}
