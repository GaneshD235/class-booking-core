package com.undooschool.booking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI openAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Global Class Offering Booking API")
                .description(
                    "REST API for managing courses, offerings, sessions, and bookings on the live-learning platform.")
                .version("1.0.0")
                .contact(new Contact().name("Undooschool").email("contact@undooschool.com")))
        .servers(List.of(new Server().url("http://localhost:8080").description("Local")));
  }
}
