package com.app.ecommerce.order.api;

import java.util.List;

public interface OrderService {

  List<Order> list();
  Order findByUuid(String uuid);
  Order create(Order order);

}
