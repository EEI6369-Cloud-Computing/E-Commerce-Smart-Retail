package com.smart_retail.api_gateway;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthFilterTests {

    private static final String SECRET = "ci-only-test-secret-at-least-32-characters-long";

    private JwtAuthFilter filter;
    private SecretKey key;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthFilter(SECRET);
        key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void allowsPublicGetRequestsAndPreflightRequests() {
        assertAllowed(MockServerHttpRequest.get("/api/products").build());
        assertAllowed(MockServerHttpRequest.get("/api/categories").build());
        assertAllowed(MockServerHttpRequest.options("/api/orders").build());
    }

    @Test
    void allowsLoginAndRegistrationRequests() {
        assertAllowed(MockServerHttpRequest.post("/api/auth/login").build());
        assertAllowed(MockServerHttpRequest.post("/api/auth/register").build());
    }

    @Test
    void rejectsRequestWithoutAuthorizationHeader() {
        MockServerWebExchange exchange = exchangeFor(
                MockServerHttpRequest.get("/api/orders").build());

        StepVerifier.create(filter.filter(exchange, chainThatAllowsExchange()))
                .verifyComplete();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void rejectsRequestWithMalformedBearerToken() {
        MockServerWebExchange exchange = exchangeFor(
                MockServerHttpRequest.get("/api/orders")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt")
                        .build());

        StepVerifier.create(filter.filter(exchange, chainThatAllowsExchange()))
                .verifyComplete();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void allowsRequestWithValidBearerToken() {
        String token = Jwts.builder()
                .subject("customer")
                .signWith(key)
                .compact();
        MockServerWebExchange exchange = exchangeFor(
                MockServerHttpRequest.get("/api/orders")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(exchange)).thenReturn(Mono.empty());

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        verify(chain).filter(exchange);
    }

    @Test
    void filterRunsBeforeOtherGatewayFilters() {
        assertEquals(-1, filter.getOrder());
    }

    private void assertAllowed(org.springframework.mock.http.server.reactive.MockServerHttpRequest request) {
        MockServerWebExchange exchange = exchangeFor(request);
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any(MockServerWebExchange.class))).thenReturn(Mono.empty());

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        verify(chain).filter(exchange);
    }

    private MockServerWebExchange exchangeFor(MockServerHttpRequest request) {
        return MockServerWebExchange.from(request);
    }

    private GatewayFilterChain chainThatAllowsExchange() {
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any(MockServerWebExchange.class))).thenReturn(Mono.empty());
        return chain;
    }
}
