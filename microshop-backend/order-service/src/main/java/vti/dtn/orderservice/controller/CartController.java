package vti.dtn.orderservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vti.dtn.orderservice.common.request.cart.AddCartItemRequest;
import vti.dtn.orderservice.common.request.cart.UpdateCartItemRequest;
import vti.dtn.orderservice.common.response.cart.CartResponse;
import vti.dtn.orderservice.service.CartService;

import java.util.UUID;

/**
 * Gio hang cua user dang dang nhap (user lay tu JWT, KHONG lay tu URL -> khong sua duoc gio cua nguoi khac).
 * <pre>
 * GET    /api/cart                       200            xem gio
 * POST   /api/cart/items                 200 | 422      them {productId, quantity}
 * PUT    /api/cart/items/{productId}     200 | 404      doi so luong {quantity}
 * DELETE /api/cart/items/{productId}     200            bo 1 san pham
 * DELETE /api/cart                       204            xoa het
 * </pre>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    @GetMapping
    public CartResponse view(@AuthenticationPrincipal Jwt jwt) {
        return cartService.view(jwt.getSubject());
    }

    @PostMapping("/items")
    public CartResponse add(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddCartItemRequest request) {
        cartService.add(jwt.getSubject(), request.productId(), request.quantity());
        return cartService.view(jwt.getSubject());
    }

    @PutMapping("/items/{productId}")
    public CartResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID productId,
                               @Valid @RequestBody UpdateCartItemRequest request) {
        cartService.update(jwt.getSubject(), productId, request.quantity());
        return cartService.view(jwt.getSubject());
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse remove(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID productId) {
        cartService.remove(jwt.getSubject(), productId);
        return cartService.view(jwt.getSubject());
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(@AuthenticationPrincipal Jwt jwt) {
        cartService.clear(jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
