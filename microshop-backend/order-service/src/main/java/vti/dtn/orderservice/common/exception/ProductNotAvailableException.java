package vti.dtn.orderservice.common.exception;

import java.util.UUID;

/** San pham khong ton tai hoac da ngung ban (xoa mem ben product-service). */
public class ProductNotAvailableException extends RuntimeException {
    public ProductNotAvailableException(UUID productId) {
        super("San pham " + productId + " khong ton tai hoac da ngung ban");
    }
}
