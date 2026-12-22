package vti.dtn.orderservice.common.response.cart;

import java.math.BigDecimal;
import java.util.UUID;

/** 1 dong trong gio: so luong (order_db) + ten/gia (lay tu product-service). */
public record CartLineResponse(UUID productId, String productName, BigDecimal unitPrice, int quantity,
                               BigDecimal lineTotal, boolean available) {
}
