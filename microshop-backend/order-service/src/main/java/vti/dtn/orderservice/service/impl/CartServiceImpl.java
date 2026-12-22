package vti.dtn.orderservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vti.dtn.orderservice.client.ProductClient;
import vti.dtn.orderservice.client.ProductClient.ProductInfo;
import vti.dtn.orderservice.common.entity.cart.CartItem;
import vti.dtn.orderservice.common.exception.CartItemNotFoundException;
import vti.dtn.orderservice.common.exception.ProductNotAvailableException;
import vti.dtn.orderservice.common.response.cart.CartLineResponse;
import vti.dtn.orderservice.common.response.cart.CartResponse;
import vti.dtn.orderservice.repository.CartItemRepository;
import vti.dtn.orderservice.service.CartService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private static final String PRODUCT_NOT_FOUND = "(san pham khong ton tai)";

    private final CartItemRepository cartItemRepo;
    private final ProductClient productClient;

    /**
     * Ghep du lieu tu 2 service: so luong (order_db) + ten/gia (goi REST sang product-service).
     * Day la cach "join" du lieu trong microservices - khong the JOIN 2 database bang SQL.
     */
    @Override
    public CartResponse view(String userId) {
        List<CartItem> items = cartItemRepo.findByUserIdOrderByAddedAt(userId);

        if (items.isEmpty()) {
            return CartResponse.empty();
        }

        Map<UUID, ProductInfo> products = loadProducts(items);
        List<CartLineResponse> lines = items.stream().map(item -> {
            ProductInfo p = products.get(item.getProductId());
            boolean available = p != null && p.active();
            BigDecimal price = available ? p.price() : BigDecimal.ZERO;
            return new CartLineResponse(item.getProductId(), p != null ? p.name() : PRODUCT_NOT_FOUND,
                    price, item.getQuantity(), price.multiply(BigDecimal.valueOf(item.getQuantity())), available);
        }).toList();

        BigDecimal total = lines.stream().map(CartLineResponse::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(lines, total);
    }

    @Override
    @Transactional
    public void add(String userId, UUID productId, int quantity) {
        ProductInfo product = productClient.findByIds(List.of(productId)).stream()
                .findFirst()
                .filter(ProductInfo::active)
                .orElseThrow(() -> new ProductNotAvailableException(productId));

        cartItemRepo.findByUserIdAndProductId(userId, product.id())
                .ifPresentOrElse(item -> item.increase(quantity),
                        () -> cartItemRepo.save(new CartItem(userId, product.id(), quantity)));
    }

    @Override
    @Transactional
    public void update(String userId, UUID productId, int quantity) {
        CartItem item = cartItemRepo.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new CartItemNotFoundException(productId));
        item.setQuantity(quantity);
    }

    @Override
    @Transactional
    public void remove(String userId, UUID productId) {
        cartItemRepo.deleteByUserIdAndProductId(userId, productId);
    }

    @Override
    @Transactional
    public void clear(String userId) {
        cartItemRepo.deleteByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartItem> getItems(String userId) {
        return cartItemRepo.findByUserIdOrderByAddedAt(userId);
    }

    @Override
    public Map<UUID, ProductInfo> loadProducts(List<CartItem> items) {
        List<UUID> productIds = items.stream().map(CartItem::getProductId).toList();
        List<ProductInfo> productInfos = productClient.findByIds(productIds);

        return productInfos.stream()
                .collect(Collectors.toMap(ProductInfo::id, Function.identity()));
    }
}
