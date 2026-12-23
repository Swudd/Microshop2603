package vti.dtn.orderservice.service;

import vti.dtn.orderservice.common.response.order.OrderResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponse checkout(String userId, String username);

    List<OrderResponse> findMine(String userId);

    OrderResponse find(UUID id, String userId);

    OrderResponse requestPayment(UUID id, String userId);

    List<OrderResponse> findAll();

    void markPaid(UUID orderId, BigDecimal amount);

    void markPaymentFailed(UUID orderId, String reason);
    List<OrderResponse> findAllOrders();
}
