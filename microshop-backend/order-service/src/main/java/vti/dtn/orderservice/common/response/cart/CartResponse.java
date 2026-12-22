package vti.dtn.orderservice.common.response.cart;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(List<CartLineResponse> items, BigDecimal total) {
    public static CartResponse empty() {
        return new CartResponse(List.of(), BigDecimal.ZERO);
    }
}
