package br.com.climatrack.domain.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.Period;
import java.util.List;

@Entity
@DiscriminatorValue("PISO_TETO")
public class PisoTeto extends Equipamento {

    /**
     * Ambientes grandes com operacao continua: ciclo de 3 meses.
     */
    @Override
    public Period periodicidade() {
        return Period.ofMonths(3);
    }

    @Override
    public List<ItemChecklist> checklist() {
        return List.of(
                ItemChecklist.pendente("Limpar filtros de ar"),
                ItemChecklist.pendente("Higienizar serpentina"),
                ItemChecklist.pendente("Verificar dreno e bandeja"),
                ItemChecklist.pendente("Apertar conexões elétricas"),
                ItemChecklist.pendente("Testar refrigeração e aquecimento"));
    }

    @Override
    public TipoEquipamento tipo() {
        return TipoEquipamento.PISO_TETO;
    }
}
