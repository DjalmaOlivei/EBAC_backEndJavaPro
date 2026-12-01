package br.com.ebac.memelandia.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import br.com.ebac.memelandia.entities.db1.CategoriaMeme;

/**
 * Publica no Kafka mensagens para criação de categorias de memes.
 */
@Component
public class ServicoMensagemCriaCategoria {

    @Autowired 
    private KafkaTemplate<String, CategoriaMeme> kafkaTemplate;

    @Value ("${spring.kafka.topic.name.cria-categoria}")
    private String topicName;

    /**
     * Envia a categoria para o tópico configurado para criação.
     *
     * @param categoriaMeme categoria a ser enviada
     */
    public void enviarMensagem(CategoriaMeme categoriaMeme) {
        kafkaTemplate.send(topicName, categoriaMeme);
    }


}
