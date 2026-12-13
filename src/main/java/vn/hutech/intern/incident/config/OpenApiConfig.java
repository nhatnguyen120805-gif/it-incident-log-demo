package vn.hutech.intern.incident.config;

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

    @Bean
    public OpenAPI incidentOpenApi() {
        final String schemeName = "BearerAuth";
        return new OpenAPI()
            .info(new Info()
                .title("IT Incident Log Demo API")
                .version("2.0.0")
                .description("RESTful API số hóa Sổ Nhật ký Sự cố CNTT 19 cột (Dữ liệu mẫu giả lập 100%, JWT + RBAC + Flyway + Optimistic Locking @Version)")
                .contact(new Contact().name("Nguyễn Văn Nhật (HUTECH 23DTHA5)")))
            .addSecurityItem(new SecurityRequirement().addList(schemeName))
            .components(new Components().addSecuritySchemes(
                schemeName,
                new SecurityScheme()
                    .name(schemeName)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
            ));
    }
}
