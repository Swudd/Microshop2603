package vti.dtn.orderservice.common.response.cart;

import java.math.BigDecimal;
import java.util.List;

public record CartView(
        List<CartLine> items,
        BigDecimal total
) {
}