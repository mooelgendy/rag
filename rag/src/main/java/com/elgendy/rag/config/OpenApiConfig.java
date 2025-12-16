package com.elgendy.rag.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        final String apiKeyName = "X-API-KEY";

        return new OpenAPI()
                .info(new Info()
                        .title("RAG Chat Storage API")
                        .version("v1")
                        .description("Microservice for storing RAG chat sessions and messages"))
                .addSecurityItem(new SecurityRequirement().addList(apiKeyName))
                .components(new Components()
                        .addSecuritySchemes(apiKeyName,
                                new SecurityScheme()
                                        .name(apiKeyName)
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                        ));
    }
}


