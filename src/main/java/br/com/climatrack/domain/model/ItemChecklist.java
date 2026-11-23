package br.com.climatrack.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Item de checklist: usado como template pelo tipo de equipamento e
 * persistido dentro de cada servico, marcando o que foi executado.
 */
@Embeddable
public class ItemChecklist {

    @Column(name = "descricao", nullable = false, length = 200)
    private String descricao;

    @Column(name = "executado", nullable = false)
    private boolean executado;

    protected ItemChecklist() {
    }

    public ItemChecklist(String descricao, boolean executado) {
        this.descricao = descricao;
        this.executado = executado;
    }

    public static ItemChecklist pendente(String descricao) {
        return new ItemChecklist(descricao, false);
    }

    public ItemChecklist comExecucao(boolean executado) {
        return new ItemChecklist(descricao, executado);
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isExecutado() {
        return executado;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof ItemChecklist item)) {
            return false;
        }
        return executado == item.executado && Objects.equals(descricao, item.descricao);
    }

    @Override
    public int hashCode() {
        return Objects.hash(descricao, executado);
    }
}
