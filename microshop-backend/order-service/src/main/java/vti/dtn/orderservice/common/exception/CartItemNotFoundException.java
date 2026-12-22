package vti.dtn.orderservice.common.exception;

import java.util.UUID;

public class CartItemNotFoundException extends RuntimeException {
    public CartItemNotFoundException(UUID productId) {
        super("San pham " + productId + " khong co trong gio");
    }
}
