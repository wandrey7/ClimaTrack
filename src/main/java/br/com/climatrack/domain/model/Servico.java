package br.com.climatrack.domain.model;

import br.com.climatrack.domain.exception.NegocioException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Servico ja finalizado: entra direto no historico.
 * Finalizar tambem reinicia o ciclo de manutencao do equipamento e
 * calcula a garantia a partir da data de finalizacao.
 */
@Entity
@Table(name = "servico")
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tecnico_id", nullable = false)
    private Tecnico tecnico;

    @Column(name = "data_servico", nullable = false)
    private LocalDate dataServico;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(length = 1000)
    private String observacoes;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "servico_item_checklist", joinColumns = @JoinColumn(name = "servico_id"))
    @OrderColumn(name = "ordem")
    private List<ItemChecklist> itensChecklist = new ArrayList<>();

    @Embedded
    private Garantia garantia;

    protected Servico() {
    }

    /**
     * Registra um servico ja executado. A lista de itens vem do checklist do
     * proprio equipamento (polimorfico) e recebe a marcacao do tecnico.
     */
    public static Servico registrar(Equipamento equipamento, Tecnico tecnico, LocalDate dataServico,
                                    BigDecimal valor, Set<String> itensExecutados, String observacoes,
                                    int garantiaDias) {
        if (equipamento == null || tecnico == null) {
            throw new NegocioException("Equipamento e técnico são obrigatórios.");
        }
        if (dataServico == null) {
            throw new NegocioException("A data do serviço é obrigatória.");
        }
        if (valor == null || valor.signum() < 0) {
            throw new NegocioException("O valor do serviço não pode ser negativo.");
        }
        var servico = new Servico();
        servico.equipamento = equipamento;
        servico.tecnico = tecnico;
        servico.dataServico = dataServico;
        servico.valor = valor.setScale(2);
        servico.observacoes = observacoes == null || observacoes.isBlank() ? null : observacoes.trim();
        servico.itensChecklist = equipamento.checklist().stream()
                .map(item -> item.comExecucao(itensExecutados != null && itensExecutados.contains(item.getDescricao())))
                .collect(Collectors.toCollection(ArrayList::new));
        servico.garantia = Garantia.aPartirDe(dataServico, garantiaDias);

        equipamento.registrarManutencao(dataServico);
        return servico;
    }

    public boolean garantiaVigenteEm(LocalDate hoje) {
        return garantia.vigenteEm(hoje);
    }

    public long quantidadeItensExecutados() {
        return itensChecklist.stream().filter(ItemChecklist::isExecutado).count();
    }

    public Long getId() {
        return id;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public LocalDate getDataServico() {
        return dataServico;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public List<ItemChecklist> getItensChecklist() {
        return itensChecklist;
    }

    public Garantia getGarantia() {
        return garantia;
    }
}
