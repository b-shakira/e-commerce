package com.epam.ecommerce.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Configuration;

import java.security.Principal;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "E-Commerce Platform REST API",
                version = "1.0",
                description = "Spring Boot E-Commerce Platform backend with JWT Authentication"
        ),
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
    static {
        // Hide Principal from Swagger UI so it doesn't crash trying to parse it
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(Principal.class);
    }
}