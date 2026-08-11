package com.elham.teachersmanagementapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI teachersManagementOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Teachers Management API")
                        .description(
                                """
                                REST API for teacher classroom management: authentication, \
                                students, classes, attendance, tests, grading, and scores.

                                Resources are scoped to the authenticated teacher (JWT). \
                                Use **Authorize** with a Bearer access token from \
                                `POST /api/v1/auth/login` or `/register`.
                                """)
                        .version("v1"))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
                .components(new Components()
                        .addSecuritySchemes(
                                BEARER_AUTH,
                                new SecurityScheme()
                                        .name(BEARER_AUTH)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description(
                                                "Paste the `accessToken` from login/register "
                                                        + "(without the `Bearer ` prefix).")));
    }
}
