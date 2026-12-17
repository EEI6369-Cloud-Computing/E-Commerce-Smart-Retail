package com.smart_retail.order_service.client;

import com.smart_retail.order_service.dto.Dtos.ProductResponse;
import com.smart_retail.order_service.dto.Dtos.ReservationResponse;
import com.smart_retail.order_service.dto.Dtos.ReserveBody;
import com.smart_retail.order_service.exception.InsufficientStockException;
import com.smart_retail.order_service.exception.ResourceNotFoundException;
import com.smart_retail.order_service.exception.ServiceUnavailableException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventoryClientTest {

    private DiscoveryClient discoveryClient;
    private RestClient restClient;
    private RestClient.RequestHeadersUriSpec<?> getSpec;
    private RestClient.RequestHeadersSpec<?> headersSpec;
    private RestClient.RequestBodyUriSpec postSpec;
    private RestClient.ResponseSpec responseSpec;

    private InventoryClient client;

    private static final String BASE_URL =
            "http://localhost:8081";

    private static final String INTERNAL_KEY =
            "test-internal-key";

    @BeforeEach
    void setUp() {

        discoveryClient = mock(DiscoveryClient.class);
        restClient = mock(RestClient.class);

        getSpec = mock(RestClient.RequestHeadersUriSpec.class);
        headersSpec = mock(RestClient.RequestHeadersSpec.class);
        postSpec = mock(RestClient.RequestBodyUriSpec.class);
        responseSpec = mock(RestClient.ResponseSpec.class);

        client = new InventoryClient(
                discoveryClient, INTERNAL_KEY);

        ReflectionTestUtils.setField(
                client, "restClient", restClient);
    }

    private void mockDiscovery() {

        ServiceInstance instance =
                mock(ServiceInstance.class);

        when(instance.getUri())
                .thenReturn(URI.create(BASE_URL));

        when(discoveryClient.getInstances("inventory-service"))
                .thenReturn(List.of(instance));
    }

    private void mockGet() {

        mockDiscovery();

        doReturn(getSpec).when(restClient).get();

        doReturn(headersSpec).when(getSpec)
                .uri(BASE_URL + "/api/products/1");

        when(headersSpec.retrieve())
                .thenReturn(responseSpec);
    }

    private void mockReserve() {

        mockDiscovery();

        when(restClient.post()).thenReturn(postSpec);

        when(postSpec.uri(BASE_URL + "/internal/reservations"))
                .thenReturn(postSpec);

        when(postSpec.header("X-Internal-Key", INTERNAL_KEY))
                .thenReturn(postSpec);

        when(postSpec.contentType(MediaType.APPLICATION_JSON))
                .thenReturn(postSpec);

        when(postSpec.body(any(ReserveBody.class)))
                .thenReturn(postSpec);

        when(postSpec.retrieve())
                .thenReturn(responseSpec);
    }

    private void mockPost(String path) {

        mockDiscovery();

        when(restClient.post()).thenReturn(postSpec);

        when(postSpec.uri(BASE_URL + path))
                .thenReturn(postSpec);

        when(postSpec.header("X-Internal-Key", INTERNAL_KEY))
                .thenReturn(postSpec);

        when(postSpec.retrieve())
                .thenReturn(responseSpec);
    }

    private HttpClientErrorException httpError(
            HttpStatus status) {

        return HttpClientErrorException.create(
                status,
                status.getReasonPhrase(),
                new HttpHeaders(),
                new byte[0],
                null
        );
    }

    // Test 1: Successfully retrieve product information

    @Test
    void getProductSuccessfully() {

        mockGet();

        ProductResponse product = new ProductResponse(
                1L,
                "Laptop",
                "LAP-001",
                new BigDecimal("1500.00"),
                10
        );

        when(responseSpec.body(ProductResponse.class))
                .thenReturn(product);

        ProductResponse result = client.getProduct(1L);

        assertSame(product, result);
        assertEquals("Laptop", result.name());
        assertEquals(10, result.stockQuantity());
    }

    // Test 2: Product does not exist

    @Test
    void getProductThrowsNotFoundException() {

        mockGet();

        when(responseSpec.body(ProductResponse.class))
                .thenThrow(httpError(HttpStatus.NOT_FOUND));

        assertThrows(
                ResourceNotFoundException.class,
                () -> client.getProduct(1L)
        );
    }

    // Test 3: Inventory service is unreachable

    @Test
    void getProductHandlesConnectionFailure() {

        mockGet();

        when(responseSpec.body(ProductResponse.class))
                .thenThrow(new ResourceAccessException(
                        "Connection failed"));

        assertThrows(
                ServiceUnavailableException.class,
                () -> client.getProduct(1L)
        );
    }

    // Test 4: No inventory service instances available

    @Test
    void getProductRejectsUnavailableService() {

        when(discoveryClient.getInstances("inventory-service"))
                .thenReturn(List.of());

        assertThrows(
                ServiceUnavailableException.class,
                () -> client.getProduct(1L)
        );
    }

    // Test 5: Successfully reserve stock

    @Test
    void reserveSuccessfully() {

        mockReserve();

        ReservationResponse reservation =
                new ReservationResponse(
                        100L,
                        1L,
                        "Laptop",
                        "LAP-001",
                        new BigDecimal("1500.00")
                );

        when(responseSpec.body(ReservationResponse.class))
                .thenReturn(reservation);

        ReservationResponse result =
                client.reserve(1L, 2, "ORDER-001");

        assertSame(reservation, result);
        assertEquals(100L, result.reservationId());

        verify(postSpec).header(
                "X-Internal-Key", INTERNAL_KEY);

        verify(postSpec).body(
                new ReserveBody(1L, 2, "ORDER-001"));
    }

    // Test 6: Reserve a nonexistent product

    @Test
    void reserveThrowsNotFoundException() {

        mockReserve();

        when(responseSpec.body(ReservationResponse.class))
                .thenThrow(httpError(HttpStatus.NOT_FOUND));

        assertThrows(
                ResourceNotFoundException.class,
                () -> client.reserve(1L, 2, "ORDER-001")
        );
    }

    // Test 7: Insufficient stock during reservation

    @Test
    void reserveThrowsInsufficientStockException() {

        mockReserve();

        when(responseSpec.body(ReservationResponse.class))
                .thenThrow(httpError(HttpStatus.CONFLICT));

        assertThrows(
                InsufficientStockException.class,
                () -> client.reserve(1L, 100, "ORDER-001")
        );
    }

    // Test 8: Connection failure during reservation

    @Test
    void reserveHandlesConnectionFailure() {

        mockReserve();

        when(responseSpec.body(ReservationResponse.class))
                .thenThrow(new ResourceAccessException(
                        "Connection failed"));

        assertThrows(
                ServiceUnavailableException.class,
                () -> client.reserve(1L, 2, "ORDER-001")
        );
    }

    // Test 9: Successfully confirm reservation

    @Test
    void confirmSuccessfully() {

        mockPost("/internal/reservations/100/confirm");

        when(responseSpec.toBodilessEntity())
                .thenReturn(ResponseEntity.noContent().build());

        assertDoesNotThrow(() -> client.confirm(100L));

        verify(postSpec).uri(
                BASE_URL + "/internal/reservations/100/confirm");

        verify(postSpec).header(
                "X-Internal-Key", INTERNAL_KEY);

        verify(responseSpec).toBodilessEntity();
    }

    // Test 10: Successfully release reservation

    @Test
    void releaseSuccessfully() {

        mockPost("/internal/reservations/100/release");

        when(responseSpec.toBodilessEntity())
                .thenReturn(ResponseEntity.noContent().build());

        assertDoesNotThrow(() -> client.release(100L));

        verify(postSpec).uri(
                BASE_URL + "/internal/reservations/100/release");

        verify(postSpec).header(
                "X-Internal-Key", INTERNAL_KEY);

        verify(responseSpec).toBodilessEntity();
    }

    // Test 11: Connection failure during confirmation

    @Test
    void confirmHandlesConnectionFailure() {

        mockPost("/internal/reservations/100/confirm");

        when(responseSpec.toBodilessEntity())
                .thenThrow(new ResourceAccessException(
                        "Connection failed"));

        assertThrows(
                ServiceUnavailableException.class,
                () -> client.confirm(100L)
        );
    }

    // Test 12: Connection failure during release

    @Test
    void releaseHandlesConnectionFailure() {

        mockPost("/internal/reservations/100/release");

        when(responseSpec.toBodilessEntity())
                .thenThrow(new ResourceAccessException(
                        "Connection failed"));

        assertThrows(
                ServiceUnavailableException.class,
                () -> client.release(100L)
        );
    }
}
