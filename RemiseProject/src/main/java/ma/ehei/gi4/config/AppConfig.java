package ma.ehei.gi4.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import javax.sql.DataSource;

/**
 * Configuration Spring principale.
 *
 * Déclare :
 *   1. @ComponentScan → Spring scanne et enregistre automatiquement
 *      tous les @Component, @Service du package ma.ehei.gi4
 *
 *   2. DataSource H2 embarqué → créé en mémoire, initialisé avec
 *      les scripts schema.sql (structure) et data.sql (données)
 *
 *   3. JdbcTemplate → outil Spring pour exécuter des requêtes SQL
 *      (injecté dans RemiseServiceImpl3)
 */
@Configuration
@ComponentScan(basePackages = "ma.ehei.gi4")
public class AppConfig {

    /**
     * Crée et configure la base de données H2 embarquée en mémoire.
     * Les scripts SQL sont chargés depuis src/main/resources/.
     */
    @Bean
    public DataSource dataSource() {
        return new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)       // BDD embarquée H2
                .setName("remiseDB")                     // nom de la BDD
                .addScript("classpath:schema.sql")       // 1. Création de la table
                .addScript("classpath:data.sql")         // 2. Insertion des données
                .build();
    }

    /**
     * Crée un JdbcTemplate qui utilise notre DataSource H2.
     * Spring injectera ce bean dans RemiseServiceImpl3.
     */
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
