package vti.dtn.orderservice.service;

import vti.dtn.orderservice.client.ProductClient.ProductInfo;
import vti.dtn.orderservice.common.entity.cart.CartItem;
import vti.dtn.orderservice.common.response.cart.CartView;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CartService {

    CartView view(String userId);

    void add(String userId, UUID productId, int quantity);

    void update(String userId, UUID productId, int quantity);

    void remove(String userId, UUID productId);

    void clear(String userId);

    List<CartItem> rawItems(String userId);

    Map<UUID, ProductInfo> loadProducts(List<CartItem> items);
}