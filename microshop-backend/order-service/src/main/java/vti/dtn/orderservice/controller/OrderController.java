package vti.dtn.orderservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import vti.dtn.orderservice.common.entity.order.Order;
import vti.dtn.orderservice.common.response.order.OrderResponse;
import vti.dtn.orderservice.service.OrderService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> checkout(
            @AuthenticationPrincipal Jwt jwt) {

        Order order = orderService.checkout(
                jwt.getSubject(),
                jwt.getClaimAsString("preferred_username")
        );

        return ResponseEntity
                .created(URI.create("/api/orders/" + order.getId()))
                .body(OrderResponse.from(order));
    }

    @GetMapping
    public List<OrderResponse> mine(
            @AuthenticationPrincipal Jwt jwt) {

        return orderService.findMyOrders(jwt.getSubject())
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public OrderResponse get(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {

        return OrderResponse.from(
                orderService.getById(id, jwt.getSubject())
        );
    }

    @PostMapping("/{id}/payment")
    public ResponseEntity<OrderResponse> pay(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {

        Order order = orderService.requestPayment(
                id,
                jwt.getSubject()
        );

        return ResponseEntity
                .accepted()
                .body(OrderResponse.from(order));
    }
}