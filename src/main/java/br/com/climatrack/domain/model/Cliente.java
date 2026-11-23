package br.com.climatrack.domain.model;

import br.com.climatrack.domain.exception.NegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(nullable = false, length = 200)
    private String endereco;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tecnico_id", nullable = false)
    private Tecnico tecnico;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Equipamento> equipamentos = new ArrayList<>();

    protected Cliente() {
    }

    public static Cliente novo(String nome, String telefone, String endereco, Tecnico tecnico) {
        var cliente = new Cliente();
        cliente.tecnico = tecnico;
        cliente.atualizarDados(nome, telefone, endereco);
        return cliente;
    }

    public void atualizarDados(String nome, String telefone, String endereco) {
        if (nome == null || nome.isBlank()) {
            throw new NegocioException("O nome do cliente é obrigatório.");
        }
        if (telefone == null || telefone.isBlank()) {
            throw new NegocioException("O telefone do cliente é obrigatório.");
        }
        this.nome = nome.trim();
        this.telefone = telefone.trim();
        this.endereco = endereco == null ? "" : endereco.trim();
    }

    public void adicionarEquipamento(Equipamento equipamento) {
        equipamentos.add(equipamento);
        equipamento.vincularCliente(this);
    }

    public boolean possuiEquipamentos() {
        return !equipamentos.isEmpty();
    }

    /**
     * Telefone apenas com digitos, com o codigo do Brasil quando necessario,
     * no formato aceito por https://wa.me/.
     */
    public String telefoneParaWhatsapp() {
        var digitos = telefone.replaceAll("\\D", "");
        return digitos.length() <= 11 ? "55" + digitos : digitos;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEndereco() {
        return endereco;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public List<Equipamento> getEquipamentos() {
        return equipamentos;
    }
}
