package br.com.climatrack.domain.model;

import br.com.climatrack.domain.exception.NegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Abstracao central do ClimaTrack: todo o sistema trabalha com esta referencia.
 * Cada subclasse decide a periodicidade e o checklist do seu tipo (polimorfismo).
 */
@Entity
@Table(name = "equipamento")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_equipamento", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Equipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(nullable = false, length = 80)
    private String marca;

    @Column(nullable = false, length = 80)
    private String modelo;

    @Column
    private Integer btus;

    @Column(name = "local_instalacao", length = 120)
    private String localInstalacao;

    @Column(name = "data_instalacao", nullable = false)
    private LocalDate dataInstalacao;

    @Column(name = "ultima_manutencao")
    private LocalDate ultimaManutencao;

    protected Equipamento() {
    }

    /** Intervalo entre manutencoes preventivas definido pelo tipo de equipamento. */
    public abstract Period periodicidade();

    /** Itens verificados na execucao de um servico deste tipo de equipamento. */
    public abstract List<ItemChecklist> checklist();

    /** Tipo concreto, usado apenas para exibicao e selecao (a logica e polimorfica). */
    public abstract TipoEquipamento tipo();

    public void atualizarDados(String marca, String modelo, Integer btus, String localInstalacao,
                               LocalDate dataInstalacao, LocalDate hoje) {
        if (marca == null || marca.isBlank() || modelo == null || modelo.isBlank()) {
            throw new NegocioException("Marca e modelo do equipamento são obrigatórios.");
        }
        if (dataInstalacao == null) {
            throw new NegocioException("A data de instalação é obrigatória.");
        }
        if (dataInstalacao.isAfter(hoje)) {
            throw new NegocioException("A data de instalação não pode estar no futuro.");
        }
        if (ultimaManutencao != null && dataInstalacao.isAfter(ultimaManutencao)) {
            throw new NegocioException("A data de instalação não pode ser posterior à última manutenção.");
        }
        this.marca = marca.trim();
        this.modelo = modelo.trim();
        this.btus = btus;
        this.localInstalacao = localInstalacao == null ? null : localInstalacao.trim();
        this.dataInstalacao = dataInstalacao;
    }

    void vincularCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public void registrarManutencao(LocalDate data) {
        if (data.isBefore(dataInstalacao)) {
            throw new NegocioException("A data do serviço não pode ser anterior à instalação do equipamento.");
        }
        this.ultimaManutencao = data;
    }

    /** Data base do ciclo: ultima manutencao ou, se nunca houve, a data de instalacao. */
    public LocalDate baseDoCiclo() {
        return ultimaManutencao != null ? ultimaManutencao : dataInstalacao;
    }

    public LocalDate proximaManutencao() {
        return baseDoCiclo().plus(periodicidade());
    }

    /** Vencida quando a data prevista ja chegou (inclusive hoje). */
    public boolean estaVencido(LocalDate hoje) {
        return !proximaManutencao().isAfter(hoje);
    }

    /** Dias ate a proxima manutencao; negativo quando ja esta atrasada. */
    public long diasParaVencer(LocalDate hoje) {
        return ChronoUnit.DAYS.between(hoje, proximaManutencao());
    }

    public String descricao() {
        return tipo().getDescricao() + " " + marca + " " + modelo;
    }

    public String mensagemContato(String nomeTecnico) {
        return "Olá, " + cliente.getNome() + "! Aqui é " + nomeTecnico
                + ", seu técnico de ar-condicionado. Está chegando a hora da manutenção preventiva do seu "
                + descricao() + " (instalado em " + localInstalacao + "). Podemos agendar?";
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public Integer getBtus() {
        return btus;
    }

    public String getLocalInstalacao() {
        return localInstalacao;
    }

    public LocalDate getDataInstalacao() {
        return dataInstalacao;
    }

    public LocalDate getUltimaManutencao() {
        return ultimaManutencao;
    }
}
