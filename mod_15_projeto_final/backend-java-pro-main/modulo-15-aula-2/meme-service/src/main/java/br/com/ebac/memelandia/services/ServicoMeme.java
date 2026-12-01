package br.com.ebac.memelandia.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import br.com.ebac.memelandia.entities.db1.Meme;
import br.com.ebac.memelandia.repositories.db1.RepositorioMeme;

/**
 * Executa operações de persistência e validação de memes e processa eventos
 * Kafka relacionados à criação e à exclusão de memes.
 */
@Component 
public class ServicoMeme {

    @Autowired 
    private ServicoDescoberta servicoDescoberta;

    @Autowired
    private RepositorioMeme repositorioMeme;

    /**
     * Persiste o meme recebido no tópico de criação, com tentativas de
     * reprocessamento em caso de falha.
     *
     * @param meme meme recebido para persistência
     */
    @Retryable (maxAttempts = 3)
    @KafkaListener (topics = "${spring.kafka.topic.name.cria-meme}", groupId = "memelandia")
    public void novoMeme(Meme meme) {
        if (meme.getCategoriaMeme() != null) {
            meme.setCategoriaMemeId(meme.getCategoriaMeme().getId());
        }
        repositorioMeme.save(meme);
    }

    /**
     * Registra o meme cuja mensagem não pôde ser processada.
     *
     * @param meme meme associado à mensagem encaminhada para a DLT
     */
    @DltHandler 
    public void handleDlt(Meme meme) {
        System.out.println("Mensagem enviada para DLT: meme não processado " + meme);
    }

    /**
     * Recupera todos os memes persistidos.
     *
     * @return lista de memes; vazia quando não há registros
     */
    public List<Meme> listaTodosMemes() {
        return repositorioMeme.findAll();
    }

    /**
     * Busca um meme pelo identificador.
     *
     * @param id identificador do meme
     * @return meme encontrado ou {@code null} quando não existe
     */
    public Meme buscaMemePorId(Long id) {
        return repositorioMeme.findById(id).orElse(null);
    }

    /**
     * Busca os memes associados a um usuário.
     *
     * @param usuarioId identificador do usuário
     * @return lista dos memes associados; vazia quando não há registros
     */
    public List<Meme> buscaMemesPorUsuarioId(String usuarioId) {
        return repositorioMeme.findByUsuario(usuarioId);
    }

    /**
     * Exclui um meme quando ele existe.
     *
     * @param id identificador do meme
     * @return {@code true} se o meme foi encontrado e excluído;
     *         caso contrário, {@code false}
     */
    public boolean deletaMemePorId(Long id) {
        if (repositorioMeme.existsById(id)) {
            repositorioMeme.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Verifica, por meio do serviço de descoberta, se o usuário existe.
     *
     * @param ursId identificador do usuário
     * @return {@code true} se o usuário existir; caso contrário, {@code false}
     */
    public boolean validaUsuario(String ursId){
        return servicoDescoberta.existsUsuarioById(ursId);
    }

    /**
     * Verifica, por meio do serviço de descoberta, se a categoria existe.
     *
     * @param catId identificador da categoria
     * @return {@code true} se a categoria existir; caso contrário,
     *         {@code false}
     */
    public boolean validaCategoria(long catId){
        return servicoDescoberta.existsCategoriaById(catId);
    }

    /**
     * Exclui os memes associados ao usuário informado.
     *
     * @param usuarioId identificador do usuário
     * @return {@code true} se algum meme foi excluído; caso contrário,
     *         {@code false}
     */
    @KafkaListener (topics = "${spring.kafka.topic.name.deleta-usuario}", groupId = "grupo-deleta-memes")
    public boolean deletaWhereUsuarioId(String usuarioId) {
        List<Meme> memes = repositorioMeme.findByUsuario(usuarioId);
        if (!memes.isEmpty()) {
            repositorioMeme.deleteAll(memes);
            return true;
        }
        return false;
    }

}
