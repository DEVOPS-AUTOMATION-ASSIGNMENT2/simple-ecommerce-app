package com.app.ecommerce.customer;

import org.springframework.data.repository.CrudRepository;

interface CustomerRepo extends CrudRepository<CustomerEntity, Long> {

  CustomerEntity findByUsername(String username);

}
