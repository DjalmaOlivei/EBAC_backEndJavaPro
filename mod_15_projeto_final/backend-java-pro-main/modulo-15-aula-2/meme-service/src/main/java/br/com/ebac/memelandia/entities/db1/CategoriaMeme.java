package br.com.ebac.memelandia.entities.db1;

import java.sql.Date;

/*
*
* DTO local usado pelo JSON de Meme. A persistencia e a propriedade da
* categoria continuam no categoria-service.
*
*/

public class CategoriaMeme {
    private Long id;
    private String nome;
    private String descricao;
    private Date dataCadastro;
    private String usuario;

    public CategoriaMeme() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Date getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(Date dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String toString() {
        return "CategoriaMeme{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", descricao='" + descricao + '\'' +
                ", dataCadastro=" + dataCadastro +
                ", usuario='" + usuario + '\'' +
                '}';
    }
}
