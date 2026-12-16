package com.smart_retail.api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "jwt.secret=ci-only-test-secret-at-least-32-characters-long")
class ApiGatewayApplicationTests {

	@Test
	void contextLoads() {
	}

}
