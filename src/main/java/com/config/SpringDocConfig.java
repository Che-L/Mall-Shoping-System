package com.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList("Authorization"))
                .components(new Components()
                        .addSecuritySchemes("Authorization",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("Authorization")
                        )
                )
                .info(new Info()
                        .title("SwaggerUI演示")
                        .version("1.0")
                        .description("mall-tiny")
                        .contact(new Contact().name("macro"))
                );
    }

    /**
     * 扫描所有接口
     */
    @Bean
    public GroupedOpenApi apiGroup() {
        return GroupedOpenApi.builder()
                .group("mall-api")
                .packagesToScan("com.controller")  // ✅ 修正包路径
                .build();
    }

    /**
     * 只展示 /brand/** 接口
     */
    @Bean
    public GroupedOpenApi brandApi() {
        return GroupedOpenApi.builder()
                .group("brand-api")
                .packagesToScan("com.controller")  // ✅ 修正包路径
                .pathsToMatch("/brand/**")
                .build();
    }
}
