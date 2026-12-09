package vti.dtn.orderservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import vti.dtn.orderservice.common.request.cart.AddItemRequest;
import vti.dtn.orderservice.common.request.cart.UpdateQuantityRequest;
import vti.dtn.orderservice.common.response.cart.CartView;
import vti.dtn.orderservice.service.CartService;

import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartView view(@AuthenticationPrincipal Jwt jwt) {
        return cartService.view(jwt.getSubject());
    }

    @PostMapping("/items")
    public CartView add(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AddItemRequest request) {

        cartService.add(jwt.getSubject(),
                request.productId(), request.quantity());

        return cartService.view(jwt.getSubject());
    }

    @PutMapping("/items/{productId}")
    public CartView update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateQuantityRequest request) {

        cartService.update(jwt.getSubject(),
                productId, request.quantity());

        return cartService.view(jwt.getSubject());
    }

    @DeleteMapping("/items/{productId}")
    public CartView remove(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID productId) {

        cartService.remove(jwt.getSubject(), productId);

        return cartService.view(jwt.getSubject());
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(
            @AuthenticationPrincipal Jwt jwt) {

        cartService.clear(jwt.getSubject());

        return ResponseEntity.noContent().build();
    }
}