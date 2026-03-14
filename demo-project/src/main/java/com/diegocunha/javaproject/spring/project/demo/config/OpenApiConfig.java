package com.diegocunha.javaproject.spring.project.demo.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Product CRUD API",
                version = "1.0.0",
                description = "API Spring Boot para gerenciamento de produtos (CRUD)",
                contact = @Contact(name = "Diego Cunha", email = "diego@example.com"),
                license = @License(name = "MIT", url = "https://opensource.org/licenses/MIT")
        )
)
public class OpenApiConfig {
}
