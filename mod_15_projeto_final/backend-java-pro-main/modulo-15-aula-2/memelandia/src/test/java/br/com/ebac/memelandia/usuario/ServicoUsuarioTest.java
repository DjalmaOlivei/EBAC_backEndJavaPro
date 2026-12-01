package br.com.ebac.memelandia.usuario;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.ebac.memelandia.entities.db2.Usuario;
import br.com.ebac.memelandia.repositories.db2.RepositorioUsuario;
import br.com.ebac.memelandia.services.ServicoUsuario;

@ExtendWith(MockitoExtension.class)
class ServicoUsuarioTest {

    @Mock
    private RepositorioUsuario repositorioUsuario;

    @InjectMocks
    private ServicoUsuario servicoUsuario;

    @Test
    void usuarioValidoQuandoNomeEEmailAindaNaoExistem() {
        Usuario usuario = usuario("Ana", "ana@ebac.com.br");
        when(repositorioUsuario.existsByNome("Ana")).thenReturn(false);
        when(repositorioUsuario.existsByEmail("ana@ebac.com.br")).thenReturn(false);

        assertTrue(servicoUsuario.validaUsurario(usuario));
    }

    @Test
    void usuarioInvalidoQuandoNomeJaExiste() {
        Usuario usuario = usuario("Ana", "ana@ebac.com.br");
        when(repositorioUsuario.existsByNome("Ana")).thenReturn(true);

        assertFalse(servicoUsuario.validaUsurario(usuario));
    }

    @Test
    void usuarioInvalidoQuandoEmailJaExiste() {
        Usuario usuario = usuario("Ana", "ana@ebac.com.br");
        when(repositorioUsuario.existsByNome("Ana")).thenReturn(false);
        when(repositorioUsuario.existsByEmail("ana@ebac.com.br")).thenReturn(true);

        assertFalse(servicoUsuario.validaUsurario(usuario));
    }

    private Usuario usuario(String nome, String email) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        return usuario;
    }
}
