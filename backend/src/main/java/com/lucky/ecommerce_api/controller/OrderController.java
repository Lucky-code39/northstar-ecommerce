
package com.lucky.ecommerce_api.controller;

import com.lucky.ecommerce_api.dto.order.CheckoutRequest;
import com.lucky.ecommerce_api.dto.order.OrderResponse;
import com.lucky.ecommerce_api.security.AppUserPrincipal;
import com.lucky.ecommerce_api.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody CheckoutRequest request
    ) {
        OrderResponse response = orderService.checkout(
                principal.getId(), request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getMyOrders(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return ResponseEntity.ok(
                orderService.getMyOrders(
                        principal.getId(), page, size, sortBy, direction
                )
        );
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getMyOrder(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(
                orderService.getMyOrder(principal.getId(), orderId)
        );
    }
}
