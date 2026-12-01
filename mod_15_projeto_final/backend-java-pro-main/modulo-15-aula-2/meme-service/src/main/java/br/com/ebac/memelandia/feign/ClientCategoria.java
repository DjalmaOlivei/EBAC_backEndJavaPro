package br.com.ebac.memelandia.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "categoria-service", contextId = "clienteCategoria", url = "${categoria-service.url:http://localhost:8083}", path = "/categoria_meme")
public interface ClientCategoria {

    @GetMapping("/categoria/{id}/existe")
    Boolean existeCategoriaPorId(@PathVariable("id") long id);
}
