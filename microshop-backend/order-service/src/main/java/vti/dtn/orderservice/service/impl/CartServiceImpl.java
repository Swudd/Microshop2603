package vti.dtn.orderservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vti.dtn.orderservice.client.ProductClient;
import vti.dtn.orderservice.common.entity.cart.CartItem;
import vti.dtn.orderservice.common.response.cart.CartLine;
import vti.dtn.orderservice.common.response.cart.CartView;
import vti.dtn.orderservice.repository.CartItemRepository;
import vti.dtn.orderservice.service.CartService;
import vti.dtn.orderservice.client.ProductClient.ProductInfo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {




    private final CartItemRepository cartItemRepository;
    private final ProductClient productClient;

    public CartView view(String userId){
        List<CartItem> items = cartItemRepository.findByUserIdOrderByAddedAt(userId);
        if (items.isEmpty()) {
            return new CartView(List.of(), BigDecimal.ZERO);
        }
        Map<UUID, ProductInfo> products = loadProducts(items);
        List<CartLine> lines = items.stream().map(item -> {
            ProductInfo p = products.get(item.getProductId());
            boolean available = p != null && p.active();
            BigDecimal price = available ? p.price() : BigDecimal.ZERO;
            return new CartLine(item.getProductId(), p != null ? p.name() : "(san pham khong ton tai)",
                    price, item.getQuantity(), price.multiply(BigDecimal.valueOf(item.getQuantity())), available);
        }).toList();
        BigDecimal total = lines.stream().map(CartLine::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartView(lines, total);
    }

    public Map<UUID, ProductInfo> loadProducts(List<CartItem> items) {
        List<UUID> productIds = items.stream().map(CartItem::getProductId).toList();
        List<ProductInfo> productInfos = productClient.findByIds(productIds);

        return productInfos.stream().collect(Collectors.toMap(ProductInfo::id, Function.identity()));
    }
    @Override
    @Transactional
    public void add(String userId, UUID productId, int quantity) {
        ProductInfo product = productClient.findByIds(List.of(productId))
                .stream()
                .findFirst()
                .filter(ProductInfo::active)
                .orElseThrow(() ->
                        new IllegalArgumentException("San pham khong ton tai"));

        cartItemRepository.findByUserIdAndProductId(userId, product.id())
                .ifPresentOrElse(
                        item -> item.increase(quantity),
                        () -> cartItemRepository.save(
                                new CartItem(userId, product.id(), quantity))
                );
    }

    @Override
    @Transactional
    public void update(String userId, UUID productId, int quantity) {
        CartItem item = cartItemRepository
                .findByUserIdAndProductId(userId, productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("San pham khong co trong gio"));

        item.setQuantity(quantity);
    }

    @Override
    @Transactional
    public void remove(String userId, UUID productId) {
        cartItemRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Override
    @Transactional
    public void clear(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartItem> rawItems(String userId) {
        return cartItemRepository.findByUserIdOrderByAddedAt(userId);
    }
}
