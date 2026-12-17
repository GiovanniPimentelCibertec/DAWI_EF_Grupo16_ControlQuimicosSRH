package com.cibertec.quimicos.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA = "basicAuth";

    @Bean
    public OpenAPI controlQuimicosOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Control de Químicos SRH")
                        .version("1.0.0")
                        .description("API REST del proyecto del curso Desarrollo de Aplicaciones Web I: "
                                + "ingresos, consumos, químicos e historial de la lavandería sobre SQL Server.")
                        .contact(new Contact().name("Jan Giovanni Pimentel Lugo y Julio Antonio Blas Durand")))
                .components(new Components().addSecuritySchemes(ESQUEMA,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA));
    }
}
