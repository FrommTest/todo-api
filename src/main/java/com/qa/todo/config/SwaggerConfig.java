package com.qa.todo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("QA TODO App API")
                        .description("QA 팀 테스트 자동화 학습용 TODO 애플리케이션 API")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("QA Team")
                                .email("qa@example.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8082").description("로컬 개발 서버")
                ));
    }
}
