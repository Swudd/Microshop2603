package vti.dtn.orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vti.dtn.orderservice.common.entity.cart.CartItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    List<CartItem> findByUserIdOrderByAddedAt(String userId);

    Optional<CartItem> findByUserIdAndProductId(String userId, UUID productId);

    void deleteByUserIdAndProductId(String userId, UUID productId);

    void deleteByUserId(String userId);
}
