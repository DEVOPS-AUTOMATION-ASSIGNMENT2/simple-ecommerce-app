package com.app.ecommerce.orderservice.client;

import com.app.ecommerce.orderservice.order.ItemSummary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Collections;
import java.util.List;

@Component
public class InventoryClient {

  private final RestTemplate restTemplate;
  private final String inventoryServiceBaseUrl;

  public InventoryClient(RestTemplate restTemplate,
                         @Value("${inventory-service.base-url}") String inventoryServiceBaseUrl) {
    this.restTemplate = restTemplate;
    this.inventoryServiceBaseUrl = inventoryServiceBaseUrl;
  }

  public List<ItemSummary> findByUuids(List<String> uuids) {
    if (uuids == null || uuids.isEmpty()) {
      return Collections.emptyList();
    }

    MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<>();
    queryParams.put("uuids", uuids);

    URI uri = UriComponentsBuilder.fromHttpUrl(inventoryServiceBaseUrl + "/items")
       .queryParams(queryParams)
       .build(true)
       .toUri();

    RequestEntity<Void> request = new RequestEntity<>(HttpMethod.GET, uri);
    ResponseEntity<List<ItemSummary>> response = restTemplate.exchange(
       request,
       new ParameterizedTypeReference<List<ItemSummary>>() {}
    );
    return response.getBody();
  }
}
