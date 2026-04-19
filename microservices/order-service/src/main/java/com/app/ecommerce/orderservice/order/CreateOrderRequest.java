package com.app.ecommerce.orderservice.order;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

public class CreateOrderRequest {

  @NotBlank
  private String uuid;

  @NotBlank
  private String customerUsername;

  @NotEmpty
  private List<String> itemUuids;

  public String getUuid() {
    return uuid;
  }

  public void setUuid(String uuid) {
    this.uuid = uuid;
  }

  public String getCustomerUsername() {
    return customerUsername;
  }

  public void setCustomerUsername(String customerUsername) {
    this.customerUsername = customerUsername;
  }

  public List<String> getItemUuids() {
    return itemUuids;
  }

  public void setItemUuids(List<String> itemUuids) {
    this.itemUuids = itemUuids;
  }
}
