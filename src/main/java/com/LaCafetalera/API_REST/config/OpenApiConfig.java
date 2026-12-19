package com.LaCafetalera.API_REST.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "La Cafetalera API",
                version = "1.0.0",
                description = "API REST del e-commerce La Cafetalera: catalogo, categorias, usuarios, "
                        + "autenticacion JWT y pedidos. Para probar endpoints protegidos: ejecute "
                        + "POST /auth/login, copie el token y pulse 'Authorize'."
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
}
