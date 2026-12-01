package br.com.ebac.memelandia.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "memelandia", contextId = "clienteUsuario", path = "/usuario")
public interface ClientUsuario {

    @GetMapping("/usuarios/{id}/existe")
    Boolean existeUsuarioPorId(@PathVariable("id") String id);
}
