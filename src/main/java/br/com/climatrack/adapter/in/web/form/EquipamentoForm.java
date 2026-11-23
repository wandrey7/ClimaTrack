package br.com.climatrack.adapter.in.web.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class EquipamentoForm {

    @NotBlank(message = "Selecione o tipo do equipamento.")
    private String tipo;

    @NotBlank(message = "Informe a marca.")
    @Size(max = 80, message = "A marca deve ter no máximo 80 caracteres.")
    private String marca;

    @NotBlank(message = "Informe o modelo.")
    @Size(max = 80, message = "O modelo deve ter no máximo 80 caracteres.")
    private String modelo;

    @Positive(message = "A capacidade em BTUs deve ser positiva.")
    @Max(value = 100000, message = "Capacidade em BTUs inválida.")
    private Integer btus;

    @Size(max = 120, message = "O local deve ter no máximo 120 caracteres.")
    private String localInstalacao;

    @NotNull(message = "Informe a data de instalação.")
    @PastOrPresent(message = "A data de instalação não pode estar no futuro.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataInstalacao;

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getBtus() {
        return btus;
    }

    public void setBtus(Integer btus) {
        this.btus = btus;
    }

    public String getLocalInstalacao() {
        return localInstalacao;
    }

    public void setLocalInstalacao(String localInstalacao) {
        this.localInstalacao = localInstalacao;
    }

    public LocalDate getDataInstalacao() {
        return dataInstalacao;
    }

    public void setDataInstalacao(LocalDate dataInstalacao) {
        this.dataInstalacao = dataInstalacao;
    }
}
