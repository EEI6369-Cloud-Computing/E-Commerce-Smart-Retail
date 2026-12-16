package com.smart_retail.inventory_service.controller;

import com.smart_retail.inventory_service.dto.Dtos.ReservationResponse;
import com.smart_retail.inventory_service.dto.Dtos.ReserveRequest;
import com.smart_retail.inventory_service.exception.ApiException;
import com.smart_retail.inventory_service.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

// Only the order-service calls these. There is no gateway route for /internal, and each call needs the shared key.
@RestController
@RequestMapping("/internal/reservations")
public class InternalReservationController {

    private final ReservationService service;
    private final String internalKey;

    public InternalReservationController(ReservationService service, @Value("${internal.api-key}") String internalKey) {
        this.service = service;
        this.internalKey = internalKey;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserve(@RequestHeader(value = "X-Internal-Key", required = false) String key,
                                       @Valid @RequestBody ReserveRequest body) {
        check(key);
        return service.reserve(body);
    }

    @PostMapping("/{id}/confirm")
    public void confirm(@RequestHeader(value = "X-Internal-Key", required = false) String key, @PathVariable Long id) {
        check(key);
        service.confirm(id);
    }

    @PostMapping("/{id}/release")
    public void release(@RequestHeader(value = "X-Internal-Key", required = false) String key, @PathVariable Long id) {
        check(key);
        service.release(id);
    }

    private void check(String key) {
        boolean ok = key != null && MessageDigest.isEqual(
                key.getBytes(StandardCharsets.UTF_8), internalKey.getBytes(StandardCharsets.UTF_8));
        if (!ok) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Internal endpoint");
        }
    }
}
