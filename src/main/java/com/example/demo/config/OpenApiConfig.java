package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    // Informações exibidas no topo da página do Swagger UI.
    @Bean
    OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("API de Controle de Frotas")
                .version("1.0.0")
                .description("API REST para gestão de motoristas, veículos, rotas e viagens de uma empresa de logística"));
    }
}
