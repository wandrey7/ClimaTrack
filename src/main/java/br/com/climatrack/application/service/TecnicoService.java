package br.com.climatrack.application.service;

import br.com.climatrack.application.port.in.CadastrarTecnicoUseCase;
import br.com.climatrack.application.port.out.TecnicoRepositoryPort;
import br.com.climatrack.domain.exception.NegocioException;
import br.com.climatrack.domain.model.Tecnico;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
public class TecnicoService implements CadastrarTecnicoUseCase {

    private final TecnicoRepositoryPort tecnicos;
    private final PasswordEncoder passwordEncoder;

    public TecnicoService(TecnicoRepositoryPort tecnicos, PasswordEncoder passwordEncoder) {
        this.tecnicos = tecnicos;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Long cadastrar(String nome, String email, String senha) {
        if (nome == null || nome.isBlank()) {
            throw new NegocioException("O nome do técnico é obrigatório.");
        }
        if (email == null || email.isBlank()) {
            throw new NegocioException("O e-mail é obrigatório.");
        }
        if (senha == null || senha.length() < 6) {
            throw new NegocioException("A senha deve ter pelo menos 6 caracteres.");
        }
        if (tecnicos.existePorEmail(email.trim().toLowerCase(Locale.ROOT))) {
            throw new NegocioException("Já existe uma conta com este e-mail.");
        }
        var tecnico = Tecnico.novo(nome, email, passwordEncoder.encode(senha));
        return tecnicos.salvar(tecnico).getId();
    }
}
