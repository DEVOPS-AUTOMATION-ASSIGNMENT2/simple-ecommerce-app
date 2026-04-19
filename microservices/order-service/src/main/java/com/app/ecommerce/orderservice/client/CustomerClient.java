package com.app.ecommerce.orderservice.client;

import com.app.ecommerce.orderservice.order.CustomerSummary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class CustomerClient {

  private final RestTemplate restTemplate;
  private final String customerServiceBaseUrl;

  public CustomerClient(RestTemplate restTemplate,
                        @Value("${customer-service.base-url}") String customerServiceBaseUrl) {
    this.restTemplate = restTemplate;
    this.customerServiceBaseUrl = customerServiceBaseUrl;
  }

  public CustomerSummary findByUsername(String username) {
    return restTemplate.getForObject(customerServiceBaseUrl + "/customers/" + username, CustomerSummary.class);
  }
}
