package com.bookhive.feignconfig;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;

@Configuration
public class InternalServiceClientConfig {

    @Bean
    public RequestInterceptor internalServiceTokenInterceptor(
            @Value("${app.internal-service-token:}") String serviceToken) {
        if (serviceToken.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("INTERNAL_SERVICE_TOKEN must contain at least 32 UTF-8 bytes");
        }
        return requestTemplate -> {
            requestTemplate.header("X-Internal-Service-Token", serviceToken);
        };
    }
}
