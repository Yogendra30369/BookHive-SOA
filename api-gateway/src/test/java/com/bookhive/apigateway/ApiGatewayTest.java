package com.bookhive.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import reactor.core.publisher.Flux;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        classes = ApiGatewayApplication.class,
        properties = {
                "eureka.client.enabled=false",
                "spring.cloud.gateway.discovery.locator.enabled=false",
                "spring.main.web-application-type=reactive"
        })
class ApiGatewayTest {

    @Autowired RouteLocator routeLocator;

    @Test
    void configuredRoutesPointToAllBusinessServices() {
        Set<String> routes = routeLocator.getRoutes()
                .map(Route::getId)
                .collect(Collectors.toSet())
                .blockOptional()
                .orElseGet(Set::of);

        assertEquals(Set.of("auth-service", "book-service", "borrow-service", "fine-service"), routes);
    }
}
