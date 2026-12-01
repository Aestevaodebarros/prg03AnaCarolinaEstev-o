package br.com.ifba.usuario.service;

import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.exception.LoginJaCadastradoException;
import br.com.ifba.usuario.exception.UsuarioNaoEncontradoException;
import br.com.ifba.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Atividade 23: regras de negocio de Usuario. As telas falam so com este
 * servico; ele fala com o {@link UsuarioRepository}.
 *
 * Atividade 24: {@code @RequiredArgsConstructor} gera o construtor que o
 * Spring usa para injetar o repositorio (por isso o campo e {@code final}:
 * so campos final entram no construtor gerado - sem o final o repositorio
 * ficaria null e daria NullPointerException). {@code @Slf4j} cria o campo
 * {@code log}. Regra dos logs: so o LOGIN aparece nas mensagens; a senha e
 * o objeto Usuario inteiro nunca sao logados.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UsuarioService {

    private final UsuarioRepository repository;

    /**
     * Task 04 (Atividade 23): antes a tela buscava o Usuario inteiro e
     * testava {@code != null}; agora o banco so responde sim/nao.
     */
    public boolean loginJaCadastrado(String login) {
        boolean existe = repository.existsByLogin(login);
        log.debug("login {} ja cadastrado? {}", login, existe);
        return existe;
    }

    /** @throws LoginJaCadastradoException se o login ja estiver em uso. */
    public void cadastrar(Usuario usuario) {
        String login = usuario.getLogin();
        log.info("Salvando usuario: {}", login);
        if (loginJaCadastrado(login)) {
            log.warn("login ja cadastrado: {}", login);
            throw new LoginJaCadastradoException(login);
        }
        try {
            repository.save(usuario);
        } catch (RuntimeException e) {
            log.error("falha ao salvar usuario: {}", login, e);
            throw e;
        }
        log.info("Usuario cadastrado: {}", login);
    }

    public void atualizar(Usuario usuario) {
        String login = usuario.getLogin();
        log.info("Atualizando usuario: {}", login);
        try {
            repository.save(usuario);
        } catch (RuntimeException e) {
            log.error("falha ao atualizar usuario: {}", login, e);
            throw e;
        }
    }

    public void remover(Usuario usuario) {
        String login = usuario.getLogin();
        log.info("Removendo usuario: {}", login);
        try {
            repository.delete(usuario);
        } catch (RuntimeException e) {
            log.error("falha ao remover usuario: {}", login, e);
            throw e;
        }
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        Optional<Usuario> encontrado = repository.findByLogin(login);
        if (!encontrado.isPresent()) {
            log.warn("login inexistente: {}", login);
        }
        return encontrado;
    }

    /** @throws UsuarioNaoEncontradoException se nao existir usuario com o login. */
    public Usuario buscarPorLoginOuFalhar(String login) {
        return repository.findByLogin(login)
                .orElseThrow(() -> {
                    log.warn("login inexistente: {}", login);
                    return new UsuarioNaoEncontradoException(login);
                });
    }

    public List<Usuario> listarTodos() {
        return repository.findAll();
    }

    public List<Usuario> buscarPorTermo(String termo) {
        log.debug("buscando usuarios pelo termo: {}", termo);
        return repository.buscarPorLoginOuNome(termo);
    }
}
