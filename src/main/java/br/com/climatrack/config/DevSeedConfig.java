package br.com.climatrack.config;

import br.com.climatrack.application.port.in.CadastrarTecnicoUseCase;
import br.com.climatrack.application.port.out.TecnicoRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Seed de desenvolvimento: cria o tecnico padrao (e, adiante, clientes de demonstracao).
 * Senha: climatrack123
 */
@Configuration
@Profile("dev")
public class DevSeedConfig {

    @Bean
    public ApplicationRunner seedTecnico(@Value("${app.seed.demo:false}") boolean ativo,
                                         TecnicoRepositoryPort tecnicos,
                                         CadastrarTecnicoUseCase cadastrarTecnico) {
        return args -> {
            if (!ativo || tecnicos.existePorEmail("tecnico@climatrack.com")) {
                return;
            }
            cadastrarTecnico.cadastrar("Carlos Técnico", "tecnico@climatrack.com", "climatrack123");
        };
    }
}
