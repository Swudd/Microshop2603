package vti.dtn.orderservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import vti.dtn.orderservice.common.response.order.OrderResponse;
import vti.dtn.orderservice.service.OrderService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * Don hang cua user dang dang nhap:
 * <pre>
 * POST /api/orders                  201 + Location | 422   dat hang tu gio
 * GET  /api/orders                  200                    don cua toi
 * GET  /api/orders/{id}             200 | 404              chi tiet (dung de polling trang thai thanh toan)
 * POST /api/orders/{id}/payment     202 | 404 | 409        yeu cau thanh toan
 * </pre>
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {
    private static final String USERNAME_CLAIM = "preferred_username";

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> checkout(@AuthenticationPrincipal Jwt jwt) {
        log.info("Checkout|start");
        OrderResponse created = orderService.checkout(jwt.getSubject(), jwt.getClaimAsString(USERNAME_CLAIM));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<OrderResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        log.info("mine|start");
        return orderService.findMine(jwt.getSubject());
    }

    @GetMapping("/{id}")
    public OrderResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return orderService.find(id, jwt.getSubject());
    }

    @PostMapping("/{id}/payment")
    public ResponseEntity<OrderResponse> pay(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        log.info("pay|start|id|{}", id);
        return ResponseEntity.accepted().body(orderService.requestPayment(id, jwt.getSubject()));
    }
}
