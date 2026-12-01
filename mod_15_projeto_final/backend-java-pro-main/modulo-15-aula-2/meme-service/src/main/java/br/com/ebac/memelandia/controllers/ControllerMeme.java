package br.com.ebac.memelandia.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ebac.memelandia.entities.db1.Meme;
import br.com.ebac.memelandia.services.ServicoMeme;
import br.com.ebac.memelandia.services.ServicoMensagemCriaMeme;

/*
*
*           RestControler com todos os endpoints referentes a Meme @RequestMapping ("/meme")
*
*               @GetMapping("/memes")
*               @PostMapping("/memes")
*               @GetMapping("/memes/{id}")
*               @DeleteMapping("/memes/{id}")
*
 */


@RestController 
@RequestMapping ("/meme")
public class ControllerMeme {

    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(ControllerMeme.class);

    @Autowired
    private ServicoMensagemCriaMeme servicoMensagemCriaMeme;

    @Autowired 
    ServicoMeme servicoMeme;

    @GetMapping("/memes")
    public List<Meme> buscaMemes() {
        return servicoMeme.listaTodosMemes();
    }

    @PostMapping("/memes")
    public ResponseEntity<String> novoMeme(@RequestBody Meme meme) {
        LOGGER.info("================== \n Criando novo meme: {}", meme.toString());
        if(servicoMeme.validaUsuario(meme.getUsuario()) && servicoMeme.validaCategoria(meme.getCategoriaMeme().getId())){
        servicoMensagemCriaMeme.enviarMensagem(meme);
        return ResponseEntity.ok("Meme válido!!!");
        }else return ResponseEntity.badRequest().body("Meme invalido!!!");
    }

    @GetMapping("/memes/{id}")
    public Meme buscaMemePorId(@PathVariable Long id) {
        return servicoMeme.buscaMemePorId(id);
    }

    @DeleteMapping("/memes/{id}")
    public boolean deletaMemePorId(@PathVariable Long id) {
        LOGGER.info("================== \n Deletando meme com id: {}", id);
        return servicoMeme.deletaMemePorId(id);
    }

}
