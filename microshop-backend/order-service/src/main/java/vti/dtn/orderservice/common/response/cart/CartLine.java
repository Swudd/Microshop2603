package vti.dtn.orderservice.common.response.cart;

import java.math.BigDecimal;
import java.util.UUID;

public record CartLine(
        UUID productId,
        String productName,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal,
        boolean available
) {
}
