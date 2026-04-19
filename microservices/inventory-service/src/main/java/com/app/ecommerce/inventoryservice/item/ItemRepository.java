package com.app.ecommerce.inventoryservice.item;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<ItemEntity, Long> {

  Optional<ItemEntity> findByUuid(String uuid);

  List<ItemEntity> findByUuidIn(List<String> uuids);
}
