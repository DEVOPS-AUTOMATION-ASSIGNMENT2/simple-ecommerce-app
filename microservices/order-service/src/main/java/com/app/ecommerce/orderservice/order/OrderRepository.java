package com.app.ecommerce.orderservice.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

  Optional<OrderEntity> findByUuid(String uuid);
}
