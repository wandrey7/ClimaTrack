package br.com.climatrack.application.service;

import br.com.climatrack.application.port.in.CadastrarClienteUseCase;
import br.com.climatrack.application.port.in.ConsultarClientesUseCase;
import br.com.climatrack.application.port.out.ClienteRepositoryPort;
import br.com.climatrack.application.port.out.TecnicoRepositoryPort;
import br.com.climatrack.domain.exception.NegocioException;
import br.com.climatrack.domain.exception.RecursoNaoEncontradoException;
import br.com.climatrack.domain.model.Cliente;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClienteService implements CadastrarClienteUseCase, ConsultarClientesUseCase {

    private final ClienteRepositoryPort clientes;
    private final TecnicoRepositoryPort tecnicos;

    public ClienteService(ClienteRepositoryPort clientes, TecnicoRepositoryPort tecnicos) {
        this.clientes = clientes;
        this.tecnicos = tecnicos;
    }

    @Override
    public Long cadastrar(NovoCliente dados, Long tecnicoId) {
        var tecnico = tecnicos.buscarPorId(tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Técnico não encontrado."));
        var cliente = Cliente.novo(dados.nome(), dados.telefone(), dados.endereco(), tecnico);
        return clientes.salvar(cliente).getId();
    }

    @Override
    public void atualizar(Long clienteId, NovoCliente dados, Long tecnicoId) {
        var cliente = clientes.buscarPorIdETecnico(clienteId, tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
        cliente.atualizarDados(dados.nome(), dados.telefone(), dados.endereco());
        clientes.salvar(cliente);
    }

    @Override
    public void excluir(Long clienteId, Long tecnicoId) {
        var cliente = clientes.buscarPorIdETecnico(clienteId, tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
        if (cliente.possuiEquipamentos()) {
            throw new NegocioException("Exclua os equipamentos do cliente antes de removê-lo.");
        }
        clientes.remover(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> listar(Long tecnicoId) {
        return clientes.listarPorTecnico(tecnicoId);
    }

    @Override
    @Transactional(readOnly = true)
    public Cliente buscar(Long clienteId, Long tecnicoId) {
        return clientes.buscarPorIdETecnico(clienteId, tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
    }
}
