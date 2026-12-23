package vti.dtn.orderservice.service.impl;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vti.dtn.orderservice.client.ProductClient.ProductInfo;
import vti.dtn.orderservice.common.entity.cart.CartItem;
import vti.dtn.orderservice.common.entity.order.Order;
import vti.dtn.orderservice.common.entity.order.OrderStatus;
import vti.dtn.orderservice.common.exception.EmptyCartException;
import vti.dtn.orderservice.common.exception.InvalidOrderStatusException;
import vti.dtn.orderservice.common.exception.OrderNotFoundException;
import vti.dtn.orderservice.common.exception.ProductNotAvailableException;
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
    /** Custom metric -> /actuator/prometheus: microshop_orders_placed_total. */
    private static final String ORDERS_PLACED_METRIC = "microshop.orders.placed";

    private final OrderRepository orders;
    private final CartService cart;
    private final MeterRegistry meterRegistry;
    private final OrderEventPublisher events;

    /** Tao don tu gio hang. Gia lay MOI NHAT tu product-service (REST) roi "chup" lai vao order_item. */
    @Override
    @Transactional
    public OrderResponse checkout(String userId, String username) {
        log.info("Checkout|1|userId|{}|username|{}", userId, username);
        List<CartItem> items = cart.getItems(userId);
        if (items.isEmpty()) {
            log.info("Checkout|2|userId|{}|username|{}|cart is empty", userId, username);
            throw new EmptyCartException();
        }

        Map<UUID, ProductInfo> products = cart.loadProducts(items);
        Order order = new Order(userId, username);
        for (CartItem item : items) {
            ProductInfo p = products.get(item.getProductId());
            if (p == null || !p.active()) {
                log.info("checkout|3|userId|{}|username|{}| product is not available", userId, username);
                throw new ProductNotAvailableException(item.getProductId());
            }
            order.addItem(p.id(), p.name(), p.price(), item.getQuantity());
        }

        orders.save(order);
        cart.clear(userId);
        meterRegistry.counter(ORDERS_PLACED_METRIC).increment();

        log.info("Order {} placed by {} total={}", order.getId(), username, order.getTotalAmount());

        UUID eventId = UUID.randomUUID();
        events.publish(new OrderEvent.OrderPlaced(eventId, order.getId(), userId, username,
                order.getTotalAmount(), order.getItems().size(), Instant.now()));

        log.info("checkout|publish|eventId|{}|order id|{}|userId|{}", eventId, order.getId(), userId);
        return OrderResponse.from(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> findMine(String userId) {
        return orders.findTop50ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    /** Chi tim trong don CUA MINH: don cua nguoi khac -> 404 (khong lo la don do ton tai). */
    @Override
    @Transactional(readOnly = true)
    public OrderResponse find(UUID id, String userId) {
        return OrderResponse.from(getOrder(id, userId));
    }

    /**
     * Chuyen don sang PAYMENT_PROCESSING. Ket qua thanh toan (PAID / PAYMENT_FAILED) se do
     * payment-service bao ve sau (chua tich hop) -> client polling GET /api/orders/{id}.
     */
    @Override
    @Transactional
    public OrderResponse requestPayment(UUID id, String userId) {
        log.info("requestPayment|1|userId|{}|userId|{}|", userId, id);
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
    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orders.findTop100ByOrderByCreatedAtDesc().stream()
                .map(OrderResponse::from)
                .toList();
    }

    private Order getOrder(UUID id, String userId) {
        return orders.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    @Transactional
    public void markPaid(UUID orderId, BigDecimal amount) {
        log.info("markPaid|1|orderId|{}|amount|{}", orderId, amount);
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
        log.info("markPaymentFailed|1|orderId|{}|reason|{}", orderId, reason);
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
    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> findAllOrders() {
        return orders.findAll().stream()
                .map(OrderResponse::from)
                .toList();
    }
}
