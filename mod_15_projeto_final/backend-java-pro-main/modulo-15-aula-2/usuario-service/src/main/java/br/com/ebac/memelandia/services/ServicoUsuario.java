package br.com.ebac.memelandia.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import br.com.ebac.memelandia.entities.db2.Usuario;
import br.com.ebac.memelandia.repositories.db2.RepositorioUsuario;

/**
 * Executa operações de persistência e validação de usuários e processa eventos
 * de criação recebidos pelo Kafka.
 */
@Component 
public class ServicoUsuario {

    @Autowired
    private RepositorioUsuario repositorioUsuario;

    /**
     * Persiste o usuário recebido no tópico de criação, com tentativas de
     * reprocessamento em caso de falha.
     *
     * @param usuario usuário recebido para persistência
     */
    @Retryable (maxAttempts = 3)
    @KafkaListener (topics = "${spring.kafka.topic.name.cria-usuario}", groupId = "grupo-cria-usuario")
    public void novoUsuario(Usuario usuario) {
        repositorioUsuario.save(usuario);
    }

    /**
     * Registra a mensagem de usuário que não pôde ser processada.
     *
     * @param usuario usuário associado à mensagem encaminhada para a DLT
     */
    @DltHandler 
    public void dltHandler(Usuario usuario) {
        System.out.println("Mensagem enviada para a DLT:  mensagem de usuário não processada " + usuario);
    }

    /**
     * Recupera todos os usuários persistidos.
     *
     * @return lista de usuários; vazia quando não há registros
     */
    public List<Usuario> listaTodosUsuarios() {
        return repositorioUsuario.findAll();
    }

    /**
     * Busca um usuário pelo identificador.
     *
     * @param id identificador do usuário
     * @return usuário encontrado ou {@code null} quando não existe
     */
    public Usuario buscaUsuarioPorId(String id) {
        return repositorioUsuario.findById(id).orElse(null);
    }

    /**
     * Verifica se existe um usuário com o identificador informado.
     *
     * @param id identificador do usuário
     * @return {@code true} se o usuário existir; caso contrário, {@code false}
     */
    public boolean existeUsuarioPorId(String id){
        return repositorioUsuario.existsById(id);
    }

    /**
     * Exclui um usuário quando ele existe.
     *
     * @param id identificador do usuário
     * @return {@code true} se o usuário foi encontrado e excluído;
     *         caso contrário, {@code false}
     */
    public boolean deletaUsuarioPorId(String id) {
        if (repositorioUsuario.existsById(id)) {
            repositorioUsuario.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Verifica se o nome e o e-mail do usuário ainda não estão cadastrados.
     *
     * @param urs usuário cujos dados serão verificados
     * @return {@code true} quando o nome e o e-mail forem únicos
     */
    public boolean validaUsurario(Usuario urs){
        return (nomeUnico(urs) && emailValido(urs));
    }

    /**
     * Verifica se o nome do usuário ainda não está cadastrado.
     *
     * @param urs usuário cujo nome será verificado
     * @return {@code true} se o nome ainda não existir; caso contrário,
     *         {@code false}
     */
    public boolean nomeUnico(Usuario urs){
        return !repositorioUsuario.existsByNome(urs.getNome());
    }

    /**
     * Verifica se o e-mail do usuário ainda não está cadastrado.
     *
     * @param urs usuário cujo e-mail será verificado
     * @return {@code true} se o e-mail ainda não existir; caso contrário,
     *         {@code false}
     */
    public boolean emailValido(Usuario urs){
        return !repositorioUsuario.existsByEmail(urs.getEmail());
    }

}
