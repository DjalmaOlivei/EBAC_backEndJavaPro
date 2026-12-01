package br.com.ebac.memelandia.services;

import org.springframework.stereotype.Component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Value;

import br.com.ebac.memelandia.entities.db1.Meme;

/**
 * Publica no Kafka mensagens para criação de memes.
 */
@Component 
public class ServicoMensagemCriaMeme {

    @Autowired 
    private KafkaTemplate<String, Meme> kafkaTemplate;

    @Value ("${spring.kafka.topic.name.cria-meme}")
    private String topicName;

    /**
     * Envia o meme para o tópico configurado para criação.
     *
     * @param meme meme a ser enviado
     */
    public void enviarMensagem(Meme meme) {
        kafkaTemplate.send(topicName, meme);
    }

}
