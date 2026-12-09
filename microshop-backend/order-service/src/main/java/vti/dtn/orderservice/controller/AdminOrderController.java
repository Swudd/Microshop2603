package vti.dtn.orderservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vti.dtn.orderservice.common.response.order.OrderResponse;
import vti.dtn.orderservice.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<OrderResponse> findAll() {

        return orderService.findAllOrders()
                .stream()
                .map(OrderResponse::from)
                .toList();
    }
}