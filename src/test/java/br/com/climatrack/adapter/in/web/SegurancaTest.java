package br.com.climatrack.adapter.in.web;

import br.com.climatrack.application.port.in.CadastrarClienteUseCase;
import br.com.climatrack.application.port.in.CadastrarClienteUseCase.NovoCliente;
import br.com.climatrack.application.port.in.CadastrarEquipamentoUseCase;
import br.com.climatrack.application.port.in.CadastrarEquipamentoUseCase.NovoEquipamento;
import br.com.climatrack.application.port.in.CadastrarTecnicoUseCase;
import br.com.climatrack.application.port.out.EquipamentoRepositoryPort;
import br.com.climatrack.application.port.out.TecnicoRepositoryPort;
import br.com.climatrack.domain.model.Tecnico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integracao com Spring + H2 em modo PostgreSQL + Flyway.
 * Garante que um tecnico nao enxerga dados de outro e que seguranca esta ativa.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SegurancaTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private CadastrarTecnicoUseCase cadastrarTecnico;
    @Autowired
    private CadastrarClienteUseCase cadastrarCliente;
    @Autowired
    private CadastrarEquipamentoUseCase cadastrarEquipamento;
    @Autowired
    private TecnicoRepositoryPort tecnicos;
    @Autowired
    private EquipamentoRepositoryPort equipamentos;

    private Tecnico tecnicoA;
    private Tecnico tecnicoB;
    private Long clienteA;
    private Long clienteB;
    private Long equipamentoB;
    private final String sufixo = UUID.randomUUID().toString().substring(0, 8);

    @BeforeEach
    void prepararDados() {
        if (tecnicoA != null) {
            return;
        }
        var emailA = "a-" + sufixo + "@climatrack.com";
        var emailB = "b-" + sufixo + "@climatrack.com";
        cadastrarTecnico.cadastrar("Técnico A", emailA, "senha123");
        cadastrarTecnico.cadastrar("Técnico B", emailB, "senha123");
        tecnicoA = tecnicos.buscarPorEmail(emailA).orElseThrow();
        tecnicoB = tecnicos.buscarPorEmail(emailB).orElseThrow();

        clienteA = cadastrarCliente.cadastrar(new NovoCliente("Cliente do A", "11999990000", "Rua A"), tecnicoA.getId());
        clienteB = cadastrarCliente.cadastrar(new NovoCliente("Cliente do B", "11999991111", "Rua B"), tecnicoB.getId());
        equipamentoB = cadastrarEquipamento.cadastrar(new NovoEquipamento(clienteB, "SPLIT", "LG", "Dual",
                12000, "Sala", LocalDate.now().minusMonths(7)), tecnicoB.getId());
    }

    @Test
    void tecnicoAVeSomenteOsPropriosClientesNaLista() throws Exception {
        mvc.perform(get("/clientes").with(user(TecnicoPrincipal.de(tecnicoA))))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Cliente do A")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Cliente do B"))));
    }

    @Test
    void tecnicoANaoAbreClienteDoTecnicoB() throws Exception {
        mvc.perform(get("/clientes/{id}", clienteB).with(user(TecnicoPrincipal.de(tecnicoA))))
                .andExpect(status().isNotFound());
    }

    @Test
    void tecnicoANaoAbreHistoricoDeEquipamentoDoTecnicoB() throws Exception {
        mvc.perform(get("/equipamentos/{id}/historico", equipamentoB).with(user(TecnicoPrincipal.de(tecnicoA))))
                .andExpect(status().isNotFound());
    }

    @Test
    void tecnicoANaoFinalizaServicoEmEquipamentoDoTecnicoB() throws Exception {
        mvc.perform(post("/servicos")
                        .with(user(TecnicoPrincipal.de(tecnicoA)))
                        .with(csrf())
                        .param("equipamentoId", equipamentoB.toString())
                        .param("valor", "100.00"))
                .andExpect(status().isNotFound());
    }

    @Test
    void repositorioFiltraEquipamentosPorTecnico() {
        assertThat(equipamentos.listarPorTecnico(tecnicoA.getId()))
                .noneMatch(equipamento -> equipamento.getCliente().getTecnico().getId().equals(tecnicoB.getId()));
        assertThat(equipamentos.listarPorTecnico(tecnicoB.getId()))
                .anyMatch(equipamento -> equipamento.getId().equals(equipamentoB));
    }

    @Test
    void paginaDeCadastroAbreSemLogin() throws Exception {
        mvc.perform(get("/cadastro"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Criar conta")));
    }

    @Test
    void rotasExigemLogin() throws Exception {
        mvc.perform(get("/hoje"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void loginComSenhaRealFunciona() throws Exception {
        mvc.perform(formLogin("/login").user("email", tecnicoA.getEmail()).password("senha", "senha123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/**"));
    }

    @Test
    void postSemCsrfEhBloqueado() throws Exception {
        mvc.perform(post("/clientes")
                        .with(user(TecnicoPrincipal.de(tecnicoA)))
                        .param("nome", "Sem CSRF")
                        .param("telefone", "11999992222")
                        .param("endereco", "Rua C"))
                .andExpect(status().isForbidden());
    }
}
