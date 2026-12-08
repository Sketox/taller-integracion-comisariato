// Santiago Esquetini
// Parte 4: conexión a la BD, transacciones y reintentos | Taller 24-11
package edu.comisariato.api.config;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableRetry // el reintento va por fuera de la transacción, así cada intento abre una nueva
public class DatabaseConfig {

    // los datos salen de application.yml (o de las variables de entorno)
    // sin @ConfigurationProperties este bean ignoraba todo lo de spring.datasource.hikari
    @Bean
    @ConfigurationProperties("spring.datasource.hikari")
    public HikariDataSource dataSource(DataSourceProperties propiedades) {
        // si no está la variable, Spring deja el texto ${DB_PASSWORD} como clave; mejor que no arranque
        String clave = propiedades.getPassword();
        if (clave == null || clave.isBlank() || clave.startsWith("${")) {
            throw new IllegalStateException("Falta la variable de entorno DB_PASSWORD");
        }
        return propiedades.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
