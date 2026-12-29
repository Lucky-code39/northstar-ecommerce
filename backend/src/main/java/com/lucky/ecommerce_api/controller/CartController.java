
package com.lucky.ecommerce_api.controller;

import com.lucky.ecommerce_api.dto.cart.AddToCartRequest;
import com.lucky.ecommerce_api.dto.cart.CartResponse;
import com.lucky.ecommerce_api.dto.cart.UpdateCartItemRequest;
import com.lucky.ecommerce_api.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "Shopping Cart", description = "Customer shopping cart operations")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @Operation(summary = "Get customer cart", description = "Retrieves the authenticated customer's cart.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Customer role required")
    })
    public ResponseEntity<CartResponse> getCart(Principal principal) {
        return ResponseEntity.ok(
                cartService.getCart(principal.getName())
        );
    }

    @PostMapping("/items")
    @Operation(summary = "Add item to cart", description = "Adds a product or increases its quantity in the customer's cart.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item added to cart"),
            @ApiResponse(responseCode = "400", description = "Invalid quantity or request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Customer role required"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "409", description = "Insufficient stock or inactive product")
    })
    public ResponseEntity<CartResponse> addToCart(
            Principal principal,
            @Valid @RequestBody AddToCartRequest request
    ) {
        return ResponseEntity.ok(
                cartService.addToCart(principal.getName(), request)
        );
    }

    @PutMapping("/items/{cartItemId}")
    @Operation(summary = "Update cart item quantity")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart item updated"),
            @ApiResponse(responseCode = "400", description = "Invalid quantity"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Customer role required"),
            @ApiResponse(responseCode = "404", description = "Cart item not found"),
            @ApiResponse(responseCode = "409", description = "Insufficient stock")
    })
    public ResponseEntity<CartResponse> updateCartItem(
            Principal principal,
            @PathVariable Long cartItemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return ResponseEntity.ok(
                cartService.updateCartItem(
                        principal.getName(), cartItemId, request
                )
        );
    }

    @DeleteMapping("/items/{cartItemId}")
    @Operation(summary = "Remove item from cart")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart item removed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Customer role required"),
            @ApiResponse(responseCode = "404", description = "Cart item not found")
    })
    public ResponseEntity<CartResponse> removeCartItem(
            Principal principal,
            @PathVariable Long cartItemId
    ) {
        return ResponseEntity.ok(
                cartService.removeCartItem(
                        principal.getName(), cartItemId
                )
        );
    }
}
