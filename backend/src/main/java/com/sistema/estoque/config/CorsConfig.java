package com.sistema.estoque.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        
        // Permitir origens do frontend (incluindo as portas que o Vite pode usar)
        config.setAllowedOrigins(Arrays.asList(
            "http://localhost:5173",
            "http://localhost:5174",
            "http://127.0.0.1:5173",
            "http://127.0.0.1:5174"
        ));
        
        // Permitir todos os métodos HTTP (GET, POST, PUT, DELETE, OPTIONS, PATCH)
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        
        // Permitir todos os headers (necessário para Content-Type, Authorization, etc.)
        config.setAllowedHeaders(Arrays.asList("*"));
        
        // Permitir envio de credenciais (cookies, headers de autenticação)
        config.setAllowCredentials(true);
        
        // Definir tempo de cache para requisições OPTIONS (preflight)
        config.setMaxAge(3600L); // 1 hora
        
        // Aplicar esta configuração a todas as rotas da sua API
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        
        return new CorsFilter(source);
    }
}
