package com.app.ecommerce.inventoryservice.item;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/items")
public class ItemController {

  private final ItemService itemService;

  public ItemController(ItemService itemService) {
    this.itemService = itemService;
  }

  @GetMapping
  public List<ItemResponse> list(@RequestParam(value = "uuids", required = false) List<String> uuids) {
    if (uuids == null || uuids.isEmpty()) {
      return itemService.list();
    }
    return itemService.findByUuids(uuids);
  }

  @GetMapping("/{uuid}")
  public ItemResponse findByUuid(@PathVariable String uuid) {
    return itemService.findByUuid(uuid);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ItemResponse create(@Valid @RequestBody CreateItemRequest request) {
    return itemService.create(request);
  }
}
