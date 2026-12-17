package com.smart_retail.discovery_server;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

class DiscoveryServerApplicationTest {

    @Test
    void mainMethodRunsSpringApplication() {
        try (var springApplication = mockStatic(SpringApplication.class)) {

            springApplication.when(() ->
                    SpringApplication.run(
                            DiscoveryServerApplication.class,
                            new String[0]
                    )
            ).thenReturn(null);

            DiscoveryServerApplication.main(new String[0]);

            springApplication.verify(() ->
                    SpringApplication.run(
                            DiscoveryServerApplication.class,
                            new String[0]
                    )
            );
        }
    }

    @Test
    void applicationConstructorCreatesInstance() {
        DiscoveryServerApplication application =
                new DiscoveryServerApplication();

        assertNotNull(application);
    }
}