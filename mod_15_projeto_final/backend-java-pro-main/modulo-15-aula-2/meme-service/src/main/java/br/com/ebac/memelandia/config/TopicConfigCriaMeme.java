package br.com.ebac.memelandia.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/*
*
*   Config Serviço kafka para criação de uma Meme no banco de dados
*
*       Implementa
*           br.com.ebac.memelandia.services.ServicoMensagemCriaMeme
*
*       Chamada:
*           @PostMapping("/memes")
*           @br.com.ebac.memelandia.controllers.ControllerMeme.novoMeme()
*
*       Listener:
*           @br.com.ebac.memelandia.services.ServicoMeme.novoMeme()
*
*/

@Configuration 
public class TopicConfigCriaMeme {

    @Value ("${spring.kafka.topic.name.cria-meme}")
    private String topicName;

    public NewTopic newTopic() {
        return TopicBuilder.name(topicName)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
