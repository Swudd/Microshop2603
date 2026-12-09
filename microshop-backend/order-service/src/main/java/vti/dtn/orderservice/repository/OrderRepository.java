package vti.dtn.orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vti.dtn.orderservice.common.entity.order.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findTop50ByUserIdOrderByCreatedAtDesc(String userId);

    Optional<Order> findByIdAndUserId(UUID id, String userId);

    List<Order> findTop100ByOrderByCreatedAtDesc();
}