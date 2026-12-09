package vti.dtn.orderservice.common.entity.order;

import java.util.Set;

public enum OrderStatus {

    PENDING_PAYMENT,
    PAYMENT_PROCESSING,
    PAID,
    PAYMENT_FAILED;

    public boolean canMoveTo(OrderStatus next) {
        return switch (this) {
            case PENDING_PAYMENT, PAYMENT_FAILED ->
                    next == PAYMENT_PROCESSING;

            case PAYMENT_PROCESSING ->
                    Set.of(PAID, PAYMENT_FAILED).contains(next);

            case PAID -> false;
        };
    }
}