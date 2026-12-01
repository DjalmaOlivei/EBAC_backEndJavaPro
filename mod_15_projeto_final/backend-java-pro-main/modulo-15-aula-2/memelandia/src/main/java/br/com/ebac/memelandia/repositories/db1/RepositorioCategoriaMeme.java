package br.com.ebac.memelandia.repositories.db1;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.ebac.memelandia.entities.db1.CategoriaMeme;

public interface RepositorioCategoriaMeme extends JpaRepository<CategoriaMeme, Long> {
    
    List<CategoriaMeme> findByUsuario(String usuario);

}
