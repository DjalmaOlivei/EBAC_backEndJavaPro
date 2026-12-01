package br.com.ebac.memelandia.services;

import org.springframework.stereotype.Service;

import org.springframework.beans.factory.annotation.Autowired;

import br.com.ebac.memelandia.feign.ClientUsuario;
import br.com.ebac.memelandia.feign.ClientCategoria;

/**
 * Consulta, por meio dos clientes Feign, a existência de usuários e categorias
 * nos serviços registrados para descoberta.
 */
@Service
public class ServicoDescoberta {

    @Autowired
    private ClientUsuario clientUsuario;

    @Autowired
    private ClientCategoria clienteCategoria;

    /**
     * Verifica se existe um usuário com o identificador informado.
     *
     * @param id identificador do usuário
     * @return {@code true} se o usuário existir; caso contrário, {@code false}
     */
    public boolean existsUsuarioById(String id) {
        return clientUsuario.existeUsuarioPorId(id);
    }

    /**
     * Verifica se existe uma categoria com o identificador informado.
     *
     * @param id identificador da categoria
     * @return {@code true} se a categoria existir; caso contrário,
     *         {@code false}
     */
    public boolean existsCategoriaById(long id) {
        return clienteCategoria.existeCategoriaPorId(id);
    }

}
