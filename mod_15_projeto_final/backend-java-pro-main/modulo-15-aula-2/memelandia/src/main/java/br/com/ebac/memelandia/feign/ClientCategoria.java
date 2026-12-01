package br.com.ebac.memelandia.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "memelandia",contextId = "clienteCategoria", path = "/categoria_meme")
public interface ClientCategoria {

    @GetMapping("/categoria/{id}/existe")
    Boolean existeCategoriaPorId(@PathVariable("id") long id);
}
