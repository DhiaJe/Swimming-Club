package org.example.swimmanager.Config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI configuration.
 * UI available at: http://localhost:8080/swagger-ui.html
 * JSON spec at:    http://localhost:8080/v3/api-docs
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI swimManagerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("🏊 SwimManager API – Session Training")
                        .description(
                            "API REST pour la gestion des séances d'entraînement du club de natation.\n\n" +
                            "**Rôles autorisés :** ADMIN, COACH\n\n" +
                            "**Base de données :** PostgreSQL (Docker)\n\n" +
                            "**US couvertes :** 3.1 Créer | 3.2 Modifier | 3.3 Supprimer | " +
                            "3.4 Lister | 3.7 Rechercher"
                        )
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("SwimManager Dev Team")
                                .email("swimmanager@example.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT"))
                );
    }
}
