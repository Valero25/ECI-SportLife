package com.eci.sportlife.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Swagger/OpenAPI para documentación
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI sportLifeOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("ECI-SportLife API")
                .description("Plataforma de ecommerce para equipamiento deportivo")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Juan Valero")
                    .email("jvalero@eci.edu.co")
                    .url("https://github.com/Valero25"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .addSecurityItem(new SecurityRequirement().addList("Bearer JWT"))
            .components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes("Bearer JWT", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("JWT authentication token")));
    }
}
