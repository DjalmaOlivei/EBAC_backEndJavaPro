package br.com.ebac.memelandia.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import br.com.ebac.memelandia.repositories.db1.RepositorioCategoriaMeme;
import br.com.ebac.memelandia.repositories.db1.RepositorioMeme;
import br.com.ebac.memelandia.repositories.db2.RepositorioUsuario;

@Tag("destructive")
@SpringBootTest(properties = "spring.kafka.listener.auto-startup=false")
@DisplayName("Limpa base de dados")
class LimpaBaseDeDadosTest {

    @Autowired
    private RepositorioMeme repositorioMeme;

    @Autowired
    private RepositorioCategoriaMeme repositorioCategoriaMeme;

    @Autowired
    private RepositorioUsuario repositorioUsuario;

    @Value("${spring.db1.datasource.jdbc-url}")
    private String mysqlUrl;

    @Value("${spring.db2.datasource.url}")
    private String mongoUrl;

    @Test
    @DisplayName("Limpa base de dados")
    void limpaBaseDeDados() {
        assertTrue(mysqlUrl.startsWith("jdbc:mysql://localhost:3306/memelandia"),
                "A limpeza só pode ser executada no MySQL local do Memelandia");
        assertEquals("mongodb://localhost:27017/memelandia", mongoUrl,
                "A limpeza só pode ser executada no MongoDB local do Memelandia");

        repositorioMeme.deleteAllInBatch();
        repositorioCategoriaMeme.deleteAllInBatch();
        repositorioUsuario.deleteAll();

        assertEquals(0, repositorioMeme.count());
        assertEquals(0, repositorioCategoriaMeme.count());
        assertEquals(0, repositorioUsuario.count());
    }
}
