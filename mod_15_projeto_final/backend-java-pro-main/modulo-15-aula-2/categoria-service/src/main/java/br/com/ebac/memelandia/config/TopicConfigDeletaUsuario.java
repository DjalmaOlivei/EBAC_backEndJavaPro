package br.com.ebac.memelandia.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/*
*
*   Config Serviço kafka para apagar memes do usuário deletado 
*    e retirar seu id das categorias de memes criadas por ele
*
*       Implementa
*           br.com.ebac.memelandia.services.ServicoMensagemUsuario
*
*       Chamada:
*           @DeleteMapping("/usuarios/{$}")
*           @br.com.ebac.memelandia.controllers.ControllerUsuarios.deletaUsuarioPorId()
*
*       Listeners:
*           @br.com.ebac.memelandia.services.ServicoMeme.deletaWhereUsuarioId()
*           @br.com.ebac.memelandia.services.ServicoMemeCategoria.retiraUsuarioDeCategorias()
*
*/

@Configuration 
public class TopicConfigDeletaUsuario {

    @Value ("${spring.kafka.topic.name.deleta-usuario}")
    private String topicName;

    public NewTopic newTopic() {
        return TopicBuilder.name(topicName)
                .partitions(1)
                .replicas(1)
                .build();
    }

}
