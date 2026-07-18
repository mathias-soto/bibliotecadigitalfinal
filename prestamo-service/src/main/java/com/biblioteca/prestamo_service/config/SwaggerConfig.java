package com.biblioteca.prestamo_service.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info().title("Préstamo Service - Biblioteca").version("1.0").description("Préstamos, devoluciones, historial y cálculo de multas"));
    }
}
