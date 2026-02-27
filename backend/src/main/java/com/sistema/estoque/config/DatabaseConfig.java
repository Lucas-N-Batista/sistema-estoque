package com.sistema.estoque.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableJpaRepositories(basePackages = "com.sistema.estoque.repository")
@EnableTransactionManagement
public class DatabaseConfig {
    // Configuration for JPA and transaction management
}
