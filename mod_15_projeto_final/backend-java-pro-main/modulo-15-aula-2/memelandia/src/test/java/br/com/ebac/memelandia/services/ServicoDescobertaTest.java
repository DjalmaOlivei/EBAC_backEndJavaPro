package br.com.ebac.memelandia.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.ebac.memelandia.feign.ClientCategoria;
import br.com.ebac.memelandia.feign.ClientUsuario;

@ExtendWith(MockitoExtension.class)
class ServicoDescobertaTest {

    @Mock
    private ClientUsuario clientUsuario;

    @Mock
    private ClientCategoria clientCategoria;

    @InjectMocks
    private ServicoDescoberta servicoDescoberta;

    @Test
    void retornaTrueQuandoUsuarioExiste() {
        when(clientUsuario.existeUsuarioPorId("123")).thenReturn(true);

        assertTrue(servicoDescoberta.existsUsuarioById("123"));
    }

    @Test
    void retornaFalseQuandoUsuarioNaoExiste() {
        when(clientUsuario.existeUsuarioPorId("123")).thenReturn(false);

        assertFalse(servicoDescoberta.existsUsuarioById("123"));
    }

    @Test
    void retornaTrueQuandoCategoriaExiste() {
        when(clientCategoria.existeCategoriaPorId(123L)).thenReturn(true);

        assertTrue(servicoDescoberta.existsCategoriaById(123L));
    }

    @Test
    void retornaFalseQuandoCategoriaNaoExiste() {
        when(clientCategoria.existeCategoriaPorId(123L)).thenReturn(false);

        assertFalse(servicoDescoberta.existsCategoriaById(123L));
    }
}
