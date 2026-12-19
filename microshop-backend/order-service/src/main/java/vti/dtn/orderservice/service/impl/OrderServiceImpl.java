package vti.dtn.orderservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vti.dtn.orderservice.client.ProductClient;
import vti.dtn.orderservice.common.entity.cart.CartItem;
import vti.dtn.orderservice.common.entity.order.Order;
import vti.dtn.orderservice.common.entity.order.OrderStatus;
import vti.dtn.orderservice.common.response.order.OrderResponse;
import vti.dtn.orderservice.event.OrderEvent;
import vti.dtn.orderservice.repository.OrderRepository;
import vti.dtn.orderservice.service.CartService;
import vti.dtn.orderservice.service.OrderService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orders;
    private final OrderEventPublisher events;
    private final CartService cart;
    private final Meter

    @Override
    @Transactional(readOnly = true)
    public List<Order> findMyOrders(String userId) {
        return orders.findTop50ByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getById(UUID orderId, String userId) {
        return orders.findByIdAndUserId(orderId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found: " + orderId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAllOrders() {
        return orders.findTop100ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional
    public OrderResponse checkout(String userId, String username) {
        List<CartItem> items = cart.getItems(userId);
        if (items.isEmpty()) {
            throw new EmptyCartException();
        }

        Map<UUID, ProductClient.ProductInfo> products = cart.loadProducts(items);
        Order order = new Order(userId, username);
        for (CartItem item : items) {
            ProductClient.ProductInfo p = products.get(item.getProductId());
            if (p == null || !p.active()) {
                throw new ProductNotAvailableException(item.getProductId());
            }
            order.addItem(p.id(), p.name(), p.price(), item.getQuantity());
        }

        orders.save(order);
        cart.clear(userId);
        meterRegistry.counter(ORDERS_PLACED_METRIC).increment();

        log.info("Order {} placed by {} total={}",
                order.getId(), username, order.getTotalAmount());

        UUID eventId = UUID.randomUUID();
        events.publish(new OrderEvent.OrderPlaced(eventId, order.getId(), userId, username,
                order.getTotalAmount(), order.getItems().size(), Instant.now()));

        log.info("checkout|publish|eventId|{}|order id|{}|userId|{}",
                eventId, order.getId(), userId);

        return OrderResponse.from(order);
    }

    @Override
    @Transactional
    public OrderResponse requestPayment(UUID id, String userId) {
        Order order = getOrder(id, userId);
        if (!order.moveTo(OrderStatus.PAYMENT_PROCESSING, null)) {
            throw new InvalidOrderStatusException(id, order.getStatus());
        }

        log.info("Order {} request payment {}", id, order.getTotalAmount());

        events.publish(new OrderEvent.PaymentRequested(UUID.randomUUID(), order.getId(), userId,
                order.getTotalAmount(), Instant.now()));

        return OrderResponse.from(order);
    }

    @Override
    @Transactional
    public void markPaid(UUID orderId, BigDecimal amount) {
        orders.findById(orderId).ifPresent(order -> {
            if (order.moveTo(OrderStatus.PAID, null)) {
                log.info("Order {} PAID", orderId);
                events.publish(new OrderEvent.OrderPaid(UUID.randomUUID(), orderId, order.getUserId(),
                        order.getUsername(), amount, Instant.now()));
            } else {
                log.warn("Ignore PaymentSucceeded for order {} in status {}", orderId, order.getStatus());
            }
        });
    }

    @Override
    @Transactional
    public void markPaymentFailed(UUID orderId, String reason) {
        orders.findById(orderId).ifPresent(order -> {
            if (order.moveTo(OrderStatus.PAYMENT_FAILED, reason)) {
                log.info("Order {} PAYMENT_FAILED: {}", orderId, reason);
                events.publish(new OrderEvent.OrderPaymentFailed(UUID.randomUUID(), orderId, order.getUserId(),
                        order.getUsername(), reason, Instant.now()));
            } else {
                log.warn("Ignore PaymentFailed for order {} in status {}", orderId, order.getStatus());
            }
        });
    }
}