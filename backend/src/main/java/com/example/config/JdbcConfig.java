package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

/**
 * JdbcConfig - Spring Configuration for JDBC and DataSource
 */
@Configuration
@EnableTransactionManagement
public class JdbcConfig {

    /**
     * Configure JdbcTemplate bean with the DataSource
     *
     * @param dataSource The DataSource provided by Spring Boot auto-configuration
     * @return Configured JdbcTemplate bean
     */
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    /**
     * Configure Transaction Manager for JDBC operations
     *
     * @param dataSource The DataSource provided by Spring Boot auto-configuration
     * @return Configured PlatformTransactionManager bean
     */
    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
