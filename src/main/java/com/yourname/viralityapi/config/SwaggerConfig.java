package com.yourname.viralityapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI viralityOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("Virality API")
                        .description("Microservice for managing users, bots, posts, and comments with a Redis virality engine.")
                        .version("v0.0.1"));
    }
}
