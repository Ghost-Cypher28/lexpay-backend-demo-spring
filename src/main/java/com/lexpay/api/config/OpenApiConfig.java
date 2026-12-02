package com.lexpay.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI lexPayOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LexPay Case Management API")
                        .version("1.0.0")
                        .description("""
                                REST API for the LexPay simple case management system.

                                **Authentication**: call `POST /api/auth/login` with a seeded account, then send
                                `Authorization: Bearer <token>` on all other requests.

                                **Multi-tenancy**: every record is scoped to the caller's law firm. Super admins
                                (`isSuperAdmin = true`) can access all firms.

                                **Seeded accounts** (development only): `admin@lexpay.com` / `Admin@123`
                                (super admin) and `wayne@lexpay.com` / `secret` (firm admin).
                                """))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                                .name(BEARER_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT access token returned by /api/auth/login")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
    }
}
