package com.smart_retail.order_service.client;

import com.smart_retail.order_service.dto.Dtos.ProductResponse;
import com.smart_retail.order_service.dto.Dtos.ReservationResponse;
import com.smart_retail.order_service.dto.Dtos.ReserveBody;
import com.smart_retail.order_service.exception.InsufficientStockException;
import com.smart_retail.order_service.exception.ResourceNotFoundException;
import com.smart_retail.order_service.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class InventoryClient {

    private static final String KEY_HEADER = "X-Internal-Key";

    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;
    private final String internalKey;

    public InventoryClient(DiscoveryClient discoveryClient, @Value("${internal.api-key}") String internalKey) {
        this.discoveryClient = discoveryClient;
        this.internalKey = internalKey;

        // Don't wait forever if inventory-service is slow or down
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    // Public product info (name, sku, price, stock), used when adding to the cart
    public ProductResponse getProduct(Long productId) {
        try {
            return restClient.get()
                    .uri(baseUrl() + "/api/products/" + productId)
                    .retrieve()
                    .body(ProductResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException("Inventory service is too slow or unreachable");
        }
    }

    public ReservationResponse reserve(Long productId, int quantity, String orderRef) {
        try {
            return restClient.post()
                    .uri(baseUrl() + "/internal/reservations")
                    .header(KEY_HEADER, internalKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ReserveBody(productId, quantity, orderRef))
                    .retrieve()
                    .body(ReservationResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        } catch (HttpClientErrorException.Conflict e) {
            throw new InsufficientStockException("Not enough stock for product " + productId);
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException("Inventory service is too slow or unreachable");
        }
    }

    public void confirm(Long reservationId) {
        post("/internal/reservations/" + reservationId + "/confirm");
    }

    public void release(Long reservationId) {
        post("/internal/reservations/" + reservationId + "/release");
    }

    private void post(String path) {
        try {
            restClient.post()
                    .uri(baseUrl() + path)
                    .header(KEY_HEADER, internalKey)
                    .retrieve()
                    .toBodilessEntity();
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException("Inventory service is too slow or unreachable");
        }
    }

    private String baseUrl() {
        List<ServiceInstance> instances = discoveryClient.getInstances("inventory-service");
        if (instances.isEmpty()) {
            throw new ServiceUnavailableException("Inventory service is not available right now");
        }
        return instances.get(ThreadLocalRandom.current().nextInt(instances.size())).getUri().toString();
    }
}
