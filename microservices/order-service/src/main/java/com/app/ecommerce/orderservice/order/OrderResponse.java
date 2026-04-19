package com.app.ecommerce.orderservice.order;

import java.util.List;

public class OrderResponse {

  private String uuid;
  private CustomerSummary customer;
  private List<ItemSummary> items;

  public String getUuid() {
    return uuid;
  }

  public void setUuid(String uuid) {
    this.uuid = uuid;
  }

  public CustomerSummary getCustomer() {
    return customer;
  }

  public void setCustomer(CustomerSummary customer) {
    this.customer = customer;
  }

  public List<ItemSummary> getItems() {
    return items;
  }

  public void setItems(List<ItemSummary> items) {
    this.items = items;
  }
}
