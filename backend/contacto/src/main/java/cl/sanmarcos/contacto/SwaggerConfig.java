package cl.sanmarcos.contacto;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI configurarSwagger() {
        return new OpenAPI()
            .info(new Info()
                .title("API Contacto - Veterinaria San Marcos")
                .description("Gestion de consultas, mensajes y respuestas a clientes")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Veterinaria San Marcos")))
            .components(new Components()
                .addSecuritySchemes("bearerAuth",new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")));
    }
}