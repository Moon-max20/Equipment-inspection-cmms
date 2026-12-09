package com.zhiwei.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI zhiweiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("智维云 · 设备巡检维保平台 API")
                        .description("设备台账、巡检、七态工单、SLA、备件库存、看板与报表接口")
                        .version("1.0.0")
                        .contact(new Contact().name("李星宇"))
                        .license(new License().name("MIT")))
                .components(new Components().addSecuritySchemes(BEARER_AUTH,
                        new SecurityScheme()
                                .name(BEARER_AUTH)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("登录接口返回的 JWT，格式：Bearer <token>")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }
}
