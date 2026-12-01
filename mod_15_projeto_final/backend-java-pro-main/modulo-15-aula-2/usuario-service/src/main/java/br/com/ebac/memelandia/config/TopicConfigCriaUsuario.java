package br.com.ebac.memelandia.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/*
*
*   Config Serviço kafka para criação de um Usuário no banco de dados
*
*       Implementa
*           br.com.ebac.memelandia.services.ServicoMensagemUsuario
*
*       Chamada:
*           @PostMapping("/usuarios")
*           @br.com.ebac.memelandia.controllers.ControllerUsuarios.novoUsuario()
*
*       Listener:
*           @br.com.ebac.memelandia.services.ServicoUsuario.novoMeme()
*
*/

@Configuration 
public class TopicConfigCriaUsuario {
    
    @Value ("${spring.kafka.topic.name.cria-usuario}")
    private String topicName;

    public NewTopic newTopic() {
        return TopicBuilder.name(topicName)
                .partitions(1)
                .replicas(1)
                .build();
    }

}
