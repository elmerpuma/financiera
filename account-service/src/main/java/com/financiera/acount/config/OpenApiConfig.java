package com.financiera.acount.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI api() {
        return new OpenAPI()
                .info(new Info()
                        .title("Financiera Account Service")
                        .description("API de gestión de cuentas")
                        .version("v1")
                        .contact(new Contact().name("Soporte").email("support@example.com"))
                        .license(new License().name("Elmer Puma")))
                .servers(List.of(new Server().url("http://localhost:8081").description("local")))
                .externalDocs(new ExternalDocumentation().description("Documentación adicional"));
    }
}