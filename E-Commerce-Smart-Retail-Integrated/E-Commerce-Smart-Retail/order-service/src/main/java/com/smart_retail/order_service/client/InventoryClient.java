package com.smart_retail.order_service.client;

import com.smart_retail.order_service.dto.ProductResponse;
import com.smart_retail.order_service.exception.InsufficientStockException;
import com.smart_retail.order_service.exception.ResourceNotFoundException;
import com.smart_retail.order_service.exception.ServiceUnavailableException;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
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

    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;

    public InventoryClient(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;

        // Don't wait forever if inventory-service is slow or down
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public ProductResponse reduceStock(Long productId, int quantity) {
        List<ServiceInstance> instances = discoveryClient.getInstances("inventory-service");
        if (instances.isEmpty()) {
            throw new ServiceUnavailableException("Inventory service is not available right now");
        }

        ServiceInstance instance = instances.get(ThreadLocalRandom.current().nextInt(instances.size()));
        String url = instance.getUri() + "/api/products/" + productId + "/reduce-stock?quantity=" + quantity;

        try {
            return restClient.put()
                    .uri(url)
                    .retrieve()
                    .body(ProductResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        } catch (HttpClientErrorException.Conflict e) {
            throw new InsufficientStockException("Not enough stock for product " + productId);
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException("Inventory service is too slow or unreachable");
        }
    }
}