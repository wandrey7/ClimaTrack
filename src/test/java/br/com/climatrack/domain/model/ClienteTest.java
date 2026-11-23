package br.com.climatrack.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClienteTest {

    private final Tecnico tecnico = Tecnico.novo("Carlos", "carlos@climatrack.com", "hash");

    @Test
    void telefoneGanhaCodigoDoPaisQuandoNaoTemDDI() {
        assertThat(Cliente.novo("Maria", "(11) 99999-8888", "Rua A", tecnico).telefoneParaWhatsapp())
                .isEqualTo("5511999998888");
        assertThat(Cliente.novo("Maria", "11 3333-4444", "Rua A", tecnico).telefoneParaWhatsapp())
                .isEqualTo("551133334444");
    }

    @Test
    void telefoneComDdiEhMantido() {
        assertThat(Cliente.novo("Maria", "+55 (11) 99999-8888", "Rua A", tecnico).telefoneParaWhatsapp())
                .isEqualTo("5511999998888");
    }

    @Test
    void nomeObrigatorio() {
        assertThatThrownBy(() -> Cliente.novo("  ", "11999998888", "Rua A", tecnico))
                .hasMessageContaining("nome");
    }
}
