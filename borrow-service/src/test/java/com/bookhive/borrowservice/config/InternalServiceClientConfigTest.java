package com.bookhive.borrowservice.config;

import com.bookhive.feignconfig.InternalServiceClientConfig;
import feign.RequestTemplate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InternalServiceClientConfigTest {

    @Test
    void interceptorAddsServiceCredentialHeader() {
        String token = "test-service-token-with-at-least-32-characters";
        RequestTemplate request = new RequestTemplate();

        new InternalServiceClientConfig()
                .internalServiceTokenInterceptor(token)
                .apply(request);

        assertEquals(token, request.headers().get("X-Internal-Service-Token").iterator().next());
    }
}
