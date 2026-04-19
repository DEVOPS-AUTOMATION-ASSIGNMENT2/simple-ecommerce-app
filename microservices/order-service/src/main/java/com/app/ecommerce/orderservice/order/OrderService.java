package com.app.ecommerce.orderservice.order;

import com.app.ecommerce.orderservice.client.CustomerClient;
import com.app.ecommerce.orderservice.client.InventoryClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

  private static final Logger log = LoggerFactory.getLogger(OrderService.class);

  private final OrderRepository orderRepository;
  private final CustomerClient customerClient;
  private final InventoryClient inventoryClient;

  public OrderService(OrderRepository orderRepository,
                      CustomerClient customerClient,
                      InventoryClient inventoryClient) {
    this.orderRepository = orderRepository;
    this.customerClient = customerClient;
    this.inventoryClient = inventoryClient;
  }

  public List<OrderResponse> list() {
    return orderRepository.findAll()
       .stream()
       .map(this::hydrate)
       .collect(Collectors.toList());
  }

  public OrderResponse findByUuid(String uuid) {
    OrderEntity entity = orderRepository.findByUuid(uuid)
       .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    return hydrate(entity);
  }

  public OrderResponse create(CreateOrderRequest request) {
    log.info("Creating order {}", request.getUuid());

    CustomerSummary customer = customerClient.findByUsername(request.getCustomerUsername());
    List<ItemSummary> items = inventoryClient.findByUuids(request.getItemUuids());
    if (customer == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer must exist before creating an order");
    }
    if (items.size() != request.getItemUuids().size()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All order items must exist before creating an order");
    }

    OrderEntity entity = new OrderEntity();
    entity.setUuid(request.getUuid());
    entity.setCustomerUsername(request.getCustomerUsername());
    entity.setItemUuids(request.getItemUuids());

    OrderEntity saved = orderRepository.save(entity);
    return hydrate(saved);
  }

  private OrderResponse hydrate(OrderEntity entity) {
    OrderResponse response = new OrderResponse();
    response.setUuid(entity.getUuid());
    response.setCustomer(customerClient.findByUsername(entity.getCustomerUsername()));
    response.setItems(inventoryClient.findByUuids(entity.getItemUuids()));
    return response;
  }
}
