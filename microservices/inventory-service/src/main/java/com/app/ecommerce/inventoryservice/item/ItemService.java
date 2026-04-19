package com.app.ecommerce.inventoryservice.item;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemService {

  private static final Logger log = LoggerFactory.getLogger(ItemService.class);

  private final ItemRepository itemRepository;

  public ItemService(ItemRepository itemRepository) {
    this.itemRepository = itemRepository;
  }

  public List<ItemResponse> list() {
    return itemRepository.findAll()
       .stream()
       .map(this::toResponse)
       .collect(Collectors.toList());
  }

  public ItemResponse findByUuid(String uuid) {
    ItemEntity entity = itemRepository.findByUuid(uuid)
       .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
    return toResponse(entity);
  }

  public List<ItemResponse> findByUuids(List<String> uuids) {
    return itemRepository.findByUuidIn(uuids)
       .stream()
       .map(this::toResponse)
       .collect(Collectors.toList());
  }

  public ItemResponse create(CreateItemRequest request) {
    log.info("Creating inventory item {}", request.getUuid());
    ItemEntity entity = new ItemEntity();
    entity.setUuid(request.getUuid());
    entity.setType(request.getType());
    entity.setName(request.getName());
    entity.setPrice(request.getPrice());
    entity.setDescription(request.getDescription());
    return toResponse(itemRepository.save(entity));
  }

  private ItemResponse toResponse(ItemEntity entity) {
    ItemResponse response = new ItemResponse();
    response.setUuid(entity.getUuid());
    response.setType(entity.getType());
    response.setName(entity.getName());
    response.setPrice(entity.getPrice());
    response.setDescription(entity.getDescription());
    return response;
  }
}
