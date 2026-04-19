package com.app.ecommerce.customerservice.customer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

  private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

  private final CustomerRepository customerRepository;

  public CustomerService(CustomerRepository customerRepository) {
    this.customerRepository = customerRepository;
  }

  public List<CustomerResponse> list() {
    return customerRepository.findAll()
       .stream()
       .map(this::toResponse)
       .collect(Collectors.toList());
  }

  public CustomerResponse findByUsername(String username) {
    CustomerEntity entity = customerRepository.findByUsername(username)
       .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
    return toResponse(entity);
  }

  public CustomerResponse create(CreateCustomerRequest request) {
    log.info("Creating customer {}", request.getUsername());
    CustomerEntity entity = new CustomerEntity();
    entity.setUsername(request.getUsername());
    entity.setFirstName(request.getFirstName());
    entity.setLastName(request.getLastName());
    return toResponse(customerRepository.save(entity));
  }

  private CustomerResponse toResponse(CustomerEntity entity) {
    CustomerResponse response = new CustomerResponse();
    response.setUsername(entity.getUsername());
    response.setFirstName(entity.getFirstName());
    response.setLastName(entity.getLastName());
    return response;
  }
}
