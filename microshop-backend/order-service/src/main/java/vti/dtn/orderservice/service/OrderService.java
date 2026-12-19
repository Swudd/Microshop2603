package vti.dtn.orderservice.service;

import vti.dtn.orderservice.common.entity.order.Order;
import vti.dtn.orderservice.common.response.order.OrderResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface OrderService {

    OrderResponse checkout(String userId, String username);

    List<Order> findMyOrders(String userId);

    Order getById(UUID orderId, String userId);

    OrderResponse requestPayment(UUID orderId, String userId);

    List<Order> findAllOrders();

    void markPaid(UUID orderId, BigDecimal amount);

    void markPaymentFailed(UUID orderId, String reason);
}