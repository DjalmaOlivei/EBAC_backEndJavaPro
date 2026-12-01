package br.com.ebac.memelandia.config;

import java.util.HashMap;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/*
*
*    Configurações do banco de dados mySQL:
*
*        salva neste banco os memes, suas Categorias de memes
*        e seus relacionamentos
*
*       Repositório das entidades no pacote em JPA:
*       br.com.ebac.memelandia.repositories.db1
*
*       pacote das entidades:
*       br.com.ebac.memelandia.entities.db1
*
*       aplication-properties
*       spring.db1.datasource
*
 */

@Configuration 
@EnableTransactionManagement 
@EnableJpaRepositories (
        basePackages = {
            "br.com.ebac.memelandia.repositories.db1"
        }, 
        entityManagerFactoryRef = "entityManagerFactory"
)

public class Db1Config {

    @Primary 
    @Bean( name = "dataSource")
    @ConfigurationProperties (prefix = "spring.db1.datasource")
    public DataSource dataSource() {
        return DataSourceBuilder.create().build();
    }

    @Primary 
    @Bean( name = "entityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryBean(EntityManagerFactoryBuilder builder, 
        @Qualifier("dataSource") DataSource dataSource) {

            HashMap<String, Object> properties = new HashMap<>();
            properties.put("hibernate.hbm2ddl.auto", "update");

        return builder
                .dataSource(dataSource)
                .properties(properties)
                .packages("br.com.ebac.memelandia.entities.db1")
                .persistenceUnit("db1")
                .build();
    }

    @Primary 
    @Bean( name = "transactionManager")
    public PlatformTransactionManager transactionManager(@Qualifier("entityManagerFactory") LocalContainerEntityManagerFactoryBean entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory.getObject());
    }

}
