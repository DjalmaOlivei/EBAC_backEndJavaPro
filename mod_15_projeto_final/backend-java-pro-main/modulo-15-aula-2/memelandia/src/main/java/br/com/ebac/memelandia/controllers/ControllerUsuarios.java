package br.com.ebac.memelandia.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ebac.memelandia.entities.db2.Usuario;
import br.com.ebac.memelandia.services.ServicoMensagemUsuario;
import br.com.ebac.memelandia.services.ServicoUsuario;

/*
*
*           RestControler com todos os endpoints referentes a Usuarios @RequestMapping("/usuario")
*
*               @GetMapping("/usuarios") buscaUsuarios
*               @PostMapping("/usuarios") novoUsuario
*               @GetMapping("/usuarios/{id}") buscaUsuarioPorId
*               @GetMapping("/usuarios/{id}/existe") existeUsuarioPorId
*               @DeleteMapping("/usuarios/{id}") deletaUsuarioPorId
*
 */

@RestController 
@RequestMapping ("/usuario")
public class ControllerUsuarios {

    private static final Logger LOGGER = LoggerFactory.getLogger(ControllerUsuarios.class);

    @Autowired
    private ServicoMensagemUsuario servicoMensagem;
    @Autowired
    private ServicoUsuario servicoUsuario;

    @GetMapping("/usuarios")
    public List<Usuario> buscaUsuarios() {
        return servicoUsuario.listaTodosUsuarios();
    }

    @PostMapping("/usuarios")
    public ResponseEntity<String> novoUsuario(@RequestBody Usuario usuario) {
        LOGGER.info("================== \n Criando novo usuário: {}", usuario.toString());
        if(servicoUsuario.validaUsurario(usuario)){
            servicoMensagem.enviarMensagemCriaUsuario(usuario);
            return ResponseEntity.ok("Usuario valido!!!");
        }
        else return ResponseEntity.badRequest().body("Usuário invalido !!!");
    }

    @GetMapping("/usuarios/{id}")
    public Usuario buscaUsuarioPorId(@PathVariable String id) {
        return servicoUsuario.buscaUsuarioPorId(id);
    }

    @GetMapping("/usuarios/{id}/existe")
    public boolean existeUsuarioPorId(@PathVariable String id) {
        return servicoUsuario.existeUsuarioPorId(id);
    }

    @DeleteMapping("/usuarios/{id}")
    public void deletaUsuarioPorId(@PathVariable String id) {
        LOGGER.info(" =================== \n Deletando usuário e suas informações com id: {}", id);
        servicoUsuario.deletaUsuarioPorId(id);
        servicoMensagem.enviarMensagemDeletaUsuario(id);
    }

}
