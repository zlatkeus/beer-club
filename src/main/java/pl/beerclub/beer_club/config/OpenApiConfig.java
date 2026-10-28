package pl.beerclub.beer_club.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI beerClubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Beer Club API")
                        .description("REST API for Beer Club Management System")
                        .version("1.0.0"));
    }
}
