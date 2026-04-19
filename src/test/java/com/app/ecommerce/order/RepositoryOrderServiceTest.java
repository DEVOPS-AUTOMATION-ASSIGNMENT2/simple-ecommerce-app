package com.app.ecommerce.order;

import com.app.ecommerce.customer.api.Customer;
import com.app.ecommerce.customer.api.CustomerService;
import com.app.ecommerce.inventory.api.Item;
import com.app.ecommerce.inventory.api.ItemService;
import com.app.ecommerce.order.api.Order;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RepositoryOrderServiceTest {

  @Mock
  private CustomerService customerService;

  @Mock
  private ItemService itemService;

  @Mock
  private OrderRepo orderRepo;

  private RepositoryOrderService service;

  @Before
  public void setUp() {
    service = new RepositoryOrderService();
    service.customerService = customerService;
    service.itemService = itemService;
    service.orderRepo = orderRepo;
    service.modelMapper = new ModelMapper();
  }

  @Test
  public void listReturnsHydratedOrders() {
    OrderEntity first = orderEntity("order-1", "alice", Arrays.asList("item-1", "item-2"));
    OrderEntity second = orderEntity("order-2", "bob", Collections.singletonList("item-3"));
    when(orderRepo.findAll()).thenReturn(Arrays.asList(first, second));
    when(customerService.findByUsername("alice")).thenReturn(customer("alice"));
    when(customerService.findByUsername("bob")).thenReturn(customer("bob"));
    when(itemService.findByUuids(Arrays.asList("item-1", "item-2")))
       .thenReturn(Arrays.asList(item("item-1"), item("item-2")));
    when(itemService.findByUuids(Collections.singletonList("item-3")))
       .thenReturn(Collections.singletonList(item("item-3")));

    List<Order> orders = service.list();

    assertThat(orders).hasSize(2);
    assertThat(orders).extracting(Order::getUuid).containsExactly("order-1", "order-2");
    assertThat(orders.get(0).getCustomer().getUsername()).isEqualTo("alice");
    assertThat(orders.get(0).getItems()).extracting(Item::getUuid).containsExactly("item-1", "item-2");
    assertThat(orders.get(1).getCustomer().getUsername()).isEqualTo("bob");
  }

  @Test
  public void findByUuidReturnsHydratedOrder() {
    when(orderRepo.findByUuid("order-1")).thenReturn(orderEntity("order-1", "milos", Collections.singletonList("item-1")));
    when(customerService.findByUsername("milos")).thenReturn(customer("milos"));
    when(itemService.findByUuids(Collections.singletonList("item-1")))
       .thenReturn(Collections.singletonList(item("item-1")));

    Order order = service.findByUuid("order-1");

    assertThat(order.getUuid()).isEqualTo("order-1");
    assertThat(order.getCustomer().getUsername()).isEqualTo("milos");
    assertThat(order.getItems()).extracting(Item::getUuid).containsExactly("item-1");
  }

  @Test
  public void createPersistsOrderAndReturnsHydratedResult() {
    Order input = new Order();
    input.setUuid("order-9");
    input.setCustomer(customer("ana"));
    input.setItems(Arrays.asList(item("item-1"), item("item-2")));

    when(orderRepo.save(any(OrderEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
    when(customerService.findByUsername("ana")).thenReturn(customer("ana"));
    when(itemService.findByUuids(Arrays.asList("item-1", "item-2")))
       .thenReturn(Arrays.asList(item("item-1"), item("item-2")));

    Order created = service.create(input);

    verify(orderRepo).save(any(OrderEntity.class));
    verify(customerService).findByUsername("ana");
    verify(itemService).findByUuids(eq(Arrays.asList("item-1", "item-2")));
    assertThat(created.getUuid()).isEqualTo("order-9");
    assertThat(created.getCustomer().getUsername()).isEqualTo("ana");
    assertThat(created.getItems()).extracting(Item::getUuid).containsExactly("item-1", "item-2");
  }

  private OrderEntity orderEntity(String uuid, String username, List<String> itemUuids) {
    OrderEntity entity = new OrderEntity();
    entity.setUuid(uuid);
    entity.setUsername(username);
    entity.setItems(itemUuids);
    return entity;
  }

  private Customer customer(String username) {
    Customer customer = new Customer();
    customer.setUsername(username);
    customer.setFirstName(username);
    customer.setLastName("user");
    return customer;
  }

  private Item item(String uuid) {
    Item item = new Item();
    item.setUuid(uuid);
    item.setName("Item " + uuid);
    item.setDescription("Description " + uuid);
    item.setType("type");
    item.setPrice(new BigDecimal("10.00"));
    return item;
  }
}
