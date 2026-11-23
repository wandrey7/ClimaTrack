package br.com.climatrack.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class BeanConfig {

    /**
     * Clock central: permite testes deterministicos e desacopla o dominio da data atual.
     */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
