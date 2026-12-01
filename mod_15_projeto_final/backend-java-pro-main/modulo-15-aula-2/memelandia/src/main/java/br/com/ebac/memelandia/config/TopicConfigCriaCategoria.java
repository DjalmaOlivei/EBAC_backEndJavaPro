package br.com.ebac.memelandia.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/*
*
*   Config Serviço kafka para criação de uma categoria no banco de dados
*
*       Implementa
*           br.com.ebac.memelandia.services.ServicoMensagemCriaCategoria
*
*       Chamada:
*           @PostMapping("/categorias")
*           @br.com.ebac.memelandia.controllers.ControllerMemeCategoria.novaCategoria()
*
*       Listener: 
*           @br.com.ebac.memelandia.services.ServicoMemeCategoria.novaCategoriaMeme()
*
*/

@Configuration 
public class TopicConfigCriaCategoria {

    @Value ("${spring.kafka.topic.name.cria-categoria}")
    private String topicName;

    public NewTopic newTopic() {
        return TopicBuilder.name(topicName)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
