package com.app.ecommerce.order.api;

import com.app.ecommerce.customer.api.Customer;
import com.app.ecommerce.inventory.api.Item;
import lombok.Data;

import java.util.List;

@Data
public class Order {

  private String uuid;
  private Customer customer;
  private List<Item> items;

}
