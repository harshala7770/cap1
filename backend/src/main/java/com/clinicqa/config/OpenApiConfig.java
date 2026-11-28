package com.clinicqa.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI clinicalQaOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Clinical QA API")
                .description("Clinical Question Answering with Evidence Attribution - REST API documentation")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Clinical QA Team")
                    .email("admin@clinicqa.dev")));
    }
}
