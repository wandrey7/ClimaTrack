package br.com.climatrack.config;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import br.com.climatrack.application.port.in.CadastrarTecnicoUseCase;
import br.com.climatrack.application.port.out.ClienteRepositoryPort;
import br.com.climatrack.application.port.out.ServicoRepositoryPort;
import br.com.climatrack.application.port.out.TecnicoRepositoryPort;
import br.com.climatrack.domain.model.Cliente;
import br.com.climatrack.domain.model.Equipamento;
import br.com.climatrack.domain.model.Servico;
import br.com.climatrack.domain.model.TipoEquipamento;

/**
 * Seed de desenvolvimento: tecnico tecnico@climatrack.com (senha climatrack123)
 * e 15 clientes com equipamentos dos tres tipos em datas variadas, para a fila
 * de contato ja ter dados na primeira execucao.
 */
@Configuration
@Profile("dev")
public class DevSeedConfig {

    private static final String EMAIL_SEED = "tecnico@climatrack.com";
    private static final String SENHA_SEED = "climatrack123";

    private static final String[] NOMES = {
            "Ana Paula Ribeiro", "Bruno Carvalho", "Camila Nogueira", "Diego Fontes",
            "Eduarda Lima", "Felipe Andrade", "Gabriela Dias", "Henrique Moraes",
            "Isabela Castro", "João Pedro Alves", "Karina Freitas", "Lucas Teixeira",
            "Mariana Barros", "Nelson Prado", "Olívia Ramos"
    };
    private static final String[] LOGRADOUROS = {
            "Rua das Acácias", "Avenida Central", "Rua do Comércio", "Travessa São José",
            "Rua das Palmeiras"
    };
    private static final String[] BAIRROS = {
            "Jardim América", "Centro", "Vila Nova", "Boa Vista", "Santa Rita"
    };
    private static final String[] MARCAS = {"LG", "Samsung", "Daikin", "Midea", "Elgin"};
    private static final String[] MODELOS = {"Dual Inverter", "WindFree", "EcoSaver", "Advance", "Smart"};
    private static final int[] BTUS = {9000, 12000, 18000, 24000};
    private static final String[] LOCAIS = {"Sala", "Quarto", "Escritório", "Loja", "Recepção"};

    @Bean
    public ApplicationRunner seed(@Value("${app.seed.demo:false}") boolean ativo,
                                  TecnicoRepositoryPort tecnicos,
                                  ClienteRepositoryPort clientes,
                                  ServicoRepositoryPort servicos,
                                  CadastrarTecnicoUseCase cadastrarTecnico,
                                  Clock clock) {
        return args -> {
            if (!ativo) {
                return;
            }
            if (!tecnicos.existePorEmail(EMAIL_SEED)) {
                cadastrarTecnico.cadastrar("Carlos Técnico", EMAIL_SEED, SENHA_SEED);
            }
            var tecnico = tecnicos.buscarPorEmail(EMAIL_SEED).orElseThrow();
            if (!clientes.listarPorTecnico(tecnico.getId()).isEmpty()) {
                return;
            }
            var hoje = LocalDate.now(clock);
            for (int i = 0; i < NOMES.length; i++) {
                var cliente = Cliente.novo(NOMES[i], telefone(i),
                        LOGRADOUROS[i % LOGRADOUROS.length] + ", " + (100 + i * 7) + " — "
                                + BAIRROS[i % BAIRROS.length],
                        tecnico);
                cliente.adicionarEquipamento(equipamento(i, 0, hoje));
                if (i % 4 == 0) {
                    cliente.adicionarEquipamento(equipamento(i, 1, hoje));
                }
                clientes.salvar(cliente);
                // Dois servicos no historico: um com garantia vigente e outro expirado.
                if (i == 5 || i == 6) {
                    var equipamento = cliente.getEquipamentos().get(0);
                    var data = hoje.minusMonths(i == 5 ? 2 : 6);
                    servicos.salvar(Servico.registrar(equipamento, tecnico, data, new BigDecimal("250.00"),
                            Set.of(equipamento.checklist().get(0).getDescricao()),
                            "Serviço de demonstração", 90));
                }
            }
        };
    }

    private String telefone(int indice) {
        return String.format("(11) 99999-%04d", 1000 + indice);
    }

    private Equipamento equipamento(int indice, int segundo, LocalDate hoje) {
        var tipo = TipoEquipamento.values()[(indice + segundo) % TipoEquipamento.values().length];
        var equipamento = tipo.novoEquipamento();
        int cenario = (indice + segundo) % 5;
        // Caso 4: equipamento novo, sem historico e ainda dentro do primeiro ciclo.
        var instalacao = cenario == 4 ? hoje.minusMonths(2) : hoje.minusMonths(14L + indice % 5);

        equipamento.atualizarDados(MARCAS[indice % MARCAS.length], MODELOS[indice % MODELOS.length],
                BTUS[indice % BTUS.length], LOCAIS[indice % LOCAIS.length], instalacao, hoje);

        // Variedade proposital: vencidos, a vencer e em dia.
        LocalDate ultima = switch (cenario) {
            case 0 -> hoje.minusMonths(8);
            case 1 -> hoje.minusMonths(6).minusDays(3);
            case 2 -> hoje.minusMonths(6).plusDays(9);
            case 3 -> hoje.minusMonths(2);
            default -> null;
        };
        if (ultima != null) {
            equipamento.registrarManutencao(ultima);
        }
        return equipamento;
    }
}
