package br.com.climatrack.domain.model;

import br.com.climatrack.domain.exception.NegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;

/**
 * Garantia do servico executado. Fica embutida no Servico (sem tabela propria).
 */
@Embeddable
public class Garantia {

    @Column(name = "garantia_inicio", nullable = false)
    private LocalDate inicio;

    @Column(name = "garantia_fim", nullable = false)
    private LocalDate fim;

    protected Garantia() {
    }

    public static Garantia aPartirDe(LocalDate inicio, int dias) {
        if (inicio == null) {
            throw new NegocioException("A data de início da garantia é obrigatória.");
        }
        if (dias <= 0) {
            throw new NegocioException("O prazo de garantia deve ser maior que zero.");
        }
        var garantia = new Garantia();
        garantia.inicio = inicio;
        garantia.fim = inicio.plusDays(dias);
        return garantia;
    }

    /** Vigente ate o ultimo dia do prazo, inclusive. */
    public boolean vigenteEm(LocalDate hoje) {
        return !hoje.isAfter(fim);
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public LocalDate getFim() {
        return fim;
    }
}
