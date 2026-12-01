package br.com.ebac.memelandia.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import br.com.ebac.memelandia.entities.db2.Usuario;

/**
 * Publica no Kafka mensagens para criação e exclusão de usuários.
 */
@Component
public class ServicoMensagemUsuario {

    @Autowired 
    private KafkaTemplate<String, Usuario> kafkaTemplateCriaUsuario;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplateDeletaUsuario;

    @Value ("${spring.kafka.topic.name.cria-usuario}")
    private String topicNameCriaUsuario;

    @Value ("${spring.kafka.topic.name.deleta-usuario}")
    private String topicNameDeletaUsuario;

    /**
     * Envia o usuário para o tópico configurado para criação de usuários.
     *
     * @param usuario usuário a ser enviado
     */
    public void enviarMensagemCriaUsuario(Usuario usuario) {
        kafkaTemplateCriaUsuario.send(topicNameCriaUsuario, usuario);
    }

    /**
     * Envia o identificador do usuário para o tópico configurado para exclusão.
     *
     * @param id identificador do usuário a ser excluído
     */
    public void enviarMensagemDeletaUsuario(String id) {
        kafkaTemplateDeletaUsuario.send(topicNameDeletaUsuario, id);
    }

}
