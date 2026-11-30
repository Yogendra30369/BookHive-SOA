package com.bookhive.eurekaserver;

import com.netflix.eureka.EurekaServerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = {
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "eureka.server.wait-time-in-ms-when-sync-empty=0"
})
class EurekaServerTest {

    @Autowired
    private EurekaServerConfig eurekaServerConfig;

    @Test
    void eurekaServerContextStartsWithServerConfiguration() {
        assertNotNull(eurekaServerConfig);
    }
}
