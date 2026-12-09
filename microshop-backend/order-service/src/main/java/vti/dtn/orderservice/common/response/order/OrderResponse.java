package vti.dtn.orderservice.common.response.order;

import vti.dtn.orderservice.common.entity.order.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String status,
        BigDecimal totalAmount,
        String failureReason,
        List<Item> items,
        Instant createdAt,
        Instant updatedAt,
        String username
) {
    public record Item(
            UUID productId,
            String productName,
            BigDecimal unitPrice,
            int quantity
    ) {
    }

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getStatus().name(),
                order.getTotalAmount(),
                order.getFailureReason(),
                order.getItems().stream()
                        .map(i -> new Item(
                                i.getProductId(),
                                i.getProductName(),
                                i.getUnitPrice(),
                                i.getQuantity()
                        ))
                        .toList(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getUsername()
        );
    }
}