package br.com.climatrack.domain.model;

import br.com.climatrack.domain.exception.NegocioException;

import java.util.function.Supplier;

/**
 * Cada tipo sabe criar a sua subclasse e se apresentar na tela,
 * sem que application ou adapter precisem de if/instanceof.
 */
public enum TipoEquipamento {

    SPLIT("Split", Split::new),
    CASSETE("Cassete", Cassete::new),
    PISO_TETO("Piso-teto", PisoTeto::new);

    private final String descricao;
    private final Supplier<Equipamento> fabrica;

    TipoEquipamento(String descricao, Supplier<Equipamento> fabrica) {
        this.descricao = descricao;
        this.fabrica = fabrica;
    }

    public Equipamento novoEquipamento() {
        return fabrica.get();
    }

    public String getDescricao() {
        return descricao;
    }

    public static TipoEquipamento doCodigo(String codigo) {
        try {
            return valueOf(codigo);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new NegocioException("Tipo de equipamento inválido: " + codigo);
        }
    }
}
