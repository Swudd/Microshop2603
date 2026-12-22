package vti.dtn.orderservice.common.exception;

import vti.dtn.orderservice.common.entity.order.OrderStatus;

import java.util.UUID;

/** Vd: thanh toan don da PAID hoac dang PAYMENT_PROCESSING. */
public class InvalidOrderStatusException extends RuntimeException {
    public InvalidOrderStatusException(UUID orderId, OrderStatus status) {
        super("Order " + orderId + " dang o trang thai " + status + ", khong the thanh toan");
    }
}
