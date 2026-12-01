package br.com.ebac.memelandia.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ebac.memelandia.entities.db1.CategoriaMeme;
import br.com.ebac.memelandia.services.ServicoMemeCategoria;
import br.com.ebac.memelandia.services.ServicoMensagemCriaCategoria;

/*
*
*           RestControler com todos os endpoints referentes a categoria de memes @RequestMapping("/categoria_meme")
*
*               @GetMapping("/categorias") buscaCategorias
*               @PostMapping("/categorias") novaCategoria
*               @GetMapping("/categoria/{id}") buscaCategoriaPorId
*               @GetMapping("/categoria/{id}/existe") checkCategoriaPorId
*               @DeleteMapping("/categoria/{id}") deletaCategoriaPorId
*
 */

@RestController
@RequestMapping("/categoria_meme")
public class ControllerMemeCategoria {

    private static final Logger LOGGER = LoggerFactory.getLogger(ControllerMemeCategoria.class);

    @Autowired
    private ServicoMensagemCriaCategoria servicoMensagemCriaCategoria;

    @Autowired
    private ServicoMemeCategoria servicoMemelandia;

    @GetMapping("/categorias")
    public List<CategoriaMeme> buscaCategorias() {
        return servicoMemelandia.listaTodasCategorias();
    }

    @PostMapping("/categorias")
    public void novaCategoria(@RequestBody CategoriaMeme categoriaMeme) {
        LOGGER.info("================== \n Criando nova categoria: {}", categoriaMeme.toString());
        servicoMensagemCriaCategoria.enviarMensagem(categoriaMeme);
    }

    @GetMapping("/categoria/{id}")
    public CategoriaMeme buscaCategoriaPorId(@PathVariable Long id) {
        return servicoMemelandia.buscaCategoriaPorId(id);
    }

    @GetMapping("/categoria/{id}/existe")
    public boolean checkCategoriaPorId(@PathVariable Long id) {
        return servicoMemelandia.existeCategoriaPorId(id);
    }

    @DeleteMapping("/categoria/{id}")
    public void deletaCategoriaPorId(@PathVariable Long id) {
        LOGGER.info("================== \n Deletando categoria e suas informações com id: {}", id);
        servicoMemelandia.deletaCategoriaPorId(id);
    }
}
