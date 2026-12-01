package br.com.ebac.memelandia.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import br.com.ebac.memelandia.entities.db1.CategoriaMeme;
import br.com.ebac.memelandia.repositories.db1.RepositorioCategoriaMeme;

/**
 * Gerencia categorias de memes e processa eventos Kafka relacionados à sua
 * criação e à remoção de referências a usuários.
 */
@Component
public class ServicoMemeCategoria {
    

    @Autowired
    private RepositorioCategoriaMeme repositorioCategoriaMeme;

    /**
     * Persiste a categoria recebida no tópico de criação, com tentativas de
     * reprocessamento em caso de falha.
     *
     * @param categoriaMeme categoria recebida para persistência
     */
    @Retryable (maxAttempts = 3)
    @KafkaListener (topics = "${spring.kafka.topic.name.cria-categoria}", groupId = "grupo-cria-categoria")
    public void novaCategoriaMeme(CategoriaMeme categoriaMeme) {
        repositorioCategoriaMeme.save(categoriaMeme);
    }

    /**
     * Registra a categoria cuja mensagem não pôde ser processada.
     *
     * @param categoriaMeme categoria associada à mensagem encaminhada para a DLT
     */
    @DltHandler 
    public void handleDlt(CategoriaMeme categoriaMeme) {
        System.out.println("Mensagem enviada para DLT: categoria não processada " + categoriaMeme);
    }

    /**
     * Recupera todas as categorias de memes.
     *
     * @return lista de categorias; vazia quando não há registros
     */
    public List<CategoriaMeme> listaTodasCategorias() {
        return repositorioCategoriaMeme.findAll();
    }

    /**
     * Busca uma categoria pelo identificador.
     *
     * @param id identificador da categoria
     * @return categoria encontrada ou {@code null} quando não existe
     */
    public CategoriaMeme buscaCategoriaPorId(Long id) {
        return repositorioCategoriaMeme.findById(id).orElse(null);
    }

    /**
     * Verifica se existe uma categoria com o identificador informado.
     *
     * @param id identificador da categoria
     * @return {@code true} se a categoria existir; caso contrário, {@code false}
     */
    public boolean existeCategoriaPorId(Long id) {
        return repositorioCategoriaMeme.existsById(id);
    }

    /**
     * Exclui uma categoria quando ela existe.
     *
     * @param id identificador da categoria
     * @return {@code true} se a categoria foi encontrada e excluída;
     *         caso contrário, {@code false}
     */
    public boolean deletaCategoriaPorId(Long id) {
        if (repositorioCategoriaMeme.existsById(id)) {
            repositorioCategoriaMeme.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Substitui por um marcador a referência ao usuário nas categorias
     * associadas a ele.
     *
     * @param usuarioId identificador do usuário removido
     * @return {@code true} se alguma categoria foi atualizada; caso contrário,
     *         {@code false}
     */
    @KafkaListener (topics = "${spring.kafka.topic.name.deleta-usuario}", groupId = "memelandia")
    public boolean retiraUsuarioDeCategorias(String usuarioId) {
        List<CategoriaMeme> categorias = repositorioCategoriaMeme.findByUsuario(usuarioId);
        if (categorias.isEmpty()) {
            return false;
        }
        categorias.forEach(categoria -> categoria.setUsuario("Usuario removido"));
        repositorioCategoriaMeme.saveAll(categorias);
        return true;
    }

}
