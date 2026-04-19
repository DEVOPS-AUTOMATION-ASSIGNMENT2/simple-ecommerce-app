package com.app.ecommerce.customer;

import com.app.ecommerce.customer.api.Customer;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RepositoryCustomerServiceTest {

  @Mock
  private CustomerRepo customerRepo;

  private RepositoryCustomerService service;

  @Before
  public void setUp() {
    service = new RepositoryCustomerService();
    service.customerRepo = customerRepo;
    service.modelMapper = new ModelMapper();
  }

  @Test
  public void listReturnsMappedCustomers() {
    CustomerEntity first = new CustomerEntity();
    first.setUsername("alice");
    first.setFirstName("Alice");
    first.setLastName("Walker");

    CustomerEntity second = new CustomerEntity();
    second.setUsername("bob");
    second.setFirstName("Bob");
    second.setLastName("Stone");

    when(customerRepo.findAll()).thenReturn(Arrays.asList(first, second));

    List<Customer> customers = service.list();

    assertThat(customers).hasSize(2);
    assertThat(customers).extracting(Customer::getUsername).containsExactly("alice", "bob");
    assertThat(customers).extracting(Customer::getFirstName).containsExactly("Alice", "Bob");
  }

  @Test
  public void findByUsernameReturnsMappedCustomer() {
    CustomerEntity entity = new CustomerEntity();
    entity.setUsername("milos");
    entity.setFirstName("Milos");
    entity.setLastName("Zubal");
    when(customerRepo.findByUsername("milos")).thenReturn(entity);

    Customer customer = service.findByUsername("milos");

    assertThat(customer.getUsername()).isEqualTo("milos");
    assertThat(customer.getFirstName()).isEqualTo("Milos");
    assertThat(customer.getLastName()).isEqualTo("Zubal");
  }

  @Test
  public void createMapsAndSavesCustomer() {
    Customer customer = new Customer();
    customer.setUsername("ana");
    customer.setFirstName("Ana");
    customer.setLastName("Bell");

    service.create(customer);

    verify(customerRepo).save(any(CustomerEntity.class));
  }
}
