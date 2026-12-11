package cl.sanmarcos.profesionales;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI configurarSwagger() {
        return new OpenAPI()
            .info(new Info()
                .title("API Profesionales - Veterinaria San Marcos")
                .description("Gestion de profesionales, especialidades y disponibilidad")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Veterinaria San Marcos")));
    }
}