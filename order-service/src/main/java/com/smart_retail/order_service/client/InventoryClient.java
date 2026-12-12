package com.smart_retail.order_service.client;

import com.smart_retail.order_service.dto.ProductResponse;
import com.smart_retail.order_service.exception.ResourceNotFoundException;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class InventoryClient {

    private final DiscoveryClient discoveryClient;
    private final RestClient restClient = RestClient.create();

    public InventoryClient(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    public ProductResponse reduceStock(Long productId, int quantity) {
        // 1. Ask Eureka where inventory-service lives
        List<ServiceInstance> instances = discoveryClient.getInstances("inventory-service");
        if (instances.isEmpty()) {
            throw new RuntimeException("Inventory service is not available right now");
        }

        // 2. Pick one (random, so traffic is spread if there are several copies)
        ServiceInstance instance = instances.get(ThreadLocalRandom.current().nextInt(instances.size()));

        // 3. Call it
        String url = instance.getUri() + "/api/products/" + productId + "/reduce-stock?quantity=" + quantity;

        try {
            return restClient.put()
                    .uri(url)
                    .retrieve()
                    .body(ProductResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        } catch (HttpClientErrorException.Conflict e) {
            throw new IllegalStateException("Not enough stock for product " + productId);
        }
    }
}