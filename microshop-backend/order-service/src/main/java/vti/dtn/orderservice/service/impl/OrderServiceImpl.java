package vti.dtn.orderservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vti.dtn.orderservice.common.entity.order.Order;
import vti.dtn.orderservice.repository.OrderRepository;
import vti.dtn.orderservice.service.OrderService;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Order> findMyOrders(String userId) {
        return orderRepository.findTop50ByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getById(UUID orderId, String userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found: " + orderId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAllOrders() {
        return orderRepository.findTop100ByOrderByCreatedAtDesc();
    }
    @Override
    public Order checkout(String userId, String username) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Order requestPayment(UUID orderId, String userId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void markPaid(UUID orderId, BigDecimal amount) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void markPaymentFailed(UUID orderId, String reason) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}