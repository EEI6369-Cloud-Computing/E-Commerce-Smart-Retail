
package com.smart_retail.inventory_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class InventoryServiceApplicationTest {

    @Test
    void mainStartsSpringApplication() {
        ConfigurableApplicationContext context =
                mock(ConfigurableApplicationContext.class);

        try (var mocked = mockStatic(SpringApplication.class)) {
            mocked.when(() ->
                    SpringApplication.run(
                            InventoryServiceApplication.class,
                            new String[]{}
                    )
            ).thenReturn(context);

            InventoryServiceApplication.main(new String[]{});

            mocked.verify(() ->
                    SpringApplication.run(
                            InventoryServiceApplication.class,
                            new String[]{}
                    )
            );

            assertNotNull(context);
        }
    }
}
