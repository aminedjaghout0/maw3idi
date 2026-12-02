package com.aminedjaghout.maw3idi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI configuration with the "Bearer" JWT scheme pre-wired. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI maw3idiOpenApi() {
        String schemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("Maw3idi API")
                        .version("1.0.0")
                        .description("""
                                Appointment & booking platform for local businesses.

                                Two API surfaces:
                                • Public — browse a business page, check availability, book (no account).
                                • Owner — JWT-protected dashboard: services, opening hours, appointments.

                                Get a token via POST /api/auth/login, then click "Authorize" here."""))
                .components(new Components().addSecuritySchemes(schemeName,
                        new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement().addList(schemeName));
    }
}
