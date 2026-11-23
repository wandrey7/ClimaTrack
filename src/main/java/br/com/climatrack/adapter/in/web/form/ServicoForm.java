package br.com.climatrack.adapter.in.web.form;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

public class ServicoForm {

    @NotNull(message = "Equipamento não informado.")
    private Long equipamentoId;

    @NotNull(message = "Informe o valor do serviço.")
    @DecimalMin(value = "0.00", message = "O valor não pode ser negativo.")
    @Digits(integer = 8, fraction = 2, message = "Use no máximo 2 casas decimais.")
    private BigDecimal valor;

    @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres.")
    private String observacoes;

    private Set<String> itensExecutados = new LinkedHashSet<>();

    public Long getEquipamentoId() {
        return equipamentoId;
    }

    public void setEquipamentoId(Long equipamentoId) {
        this.equipamentoId = equipamentoId;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Set<String> getItensExecutados() {
        return itensExecutados;
    }

    public void setItensExecutados(Set<String> itensExecutados) {
        this.itensExecutados = itensExecutados;
    }
}
