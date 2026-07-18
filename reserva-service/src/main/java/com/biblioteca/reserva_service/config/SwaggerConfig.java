package com.biblioteca.reserva_service.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info().title("Reserva Service - Biblioteca").version("1.0").description("Reservar libros, cancelar reservas y consultar disponibilidad"));
    }
}
