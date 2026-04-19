package com.app.ecommerce.inventory;

import com.app.ecommerce.inventory.api.Item;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RepositoryItemServiceTest {

  @Mock
  private ItemRepo itemRepo;

  private RepositoryItemService service;

  @Before
  public void setUp() {
    service = new RepositoryItemService();
    service.itemRepo = itemRepo;
    service.modelMapper = new ModelMapper();
  }

  @Test
  public void listReturnsMappedItems() {
    when(itemRepo.findAll()).thenReturn(Arrays.asList(itemEntity("item-1", "Keyboard"), itemEntity("item-2", "Mouse")));

    List<Item> items = service.list();

    assertThat(items).hasSize(2);
    assertThat(items).extracting(Item::getUuid).containsExactly("item-1", "item-2");
    assertThat(items).extracting(Item::getName).containsExactly("Keyboard", "Mouse");
  }

  @Test
  public void findByUuidReturnsMappedItem() {
    when(itemRepo.findByUuid("item-1")).thenReturn(itemEntity("item-1", "Keyboard"));

    Item item = service.findByUuid("item-1");

    assertThat(item.getUuid()).isEqualTo("item-1");
    assertThat(item.getName()).isEqualTo("Keyboard");
    assertThat(item.getPrice()).isEqualByComparingTo("99.99");
  }

  @Test
  public void findByUuidsReturnsMappedItems() {
    when(itemRepo.findAllByUuidIn(Arrays.asList("item-1", "item-2")))
       .thenReturn(Arrays.asList(itemEntity("item-1", "Keyboard"), itemEntity("item-2", "Mouse")));

    List<Item> items = service.findByUuids(Arrays.asList("item-1", "item-2"));

    assertThat(items).hasSize(2);
    assertThat(items).extracting(Item::getUuid).containsExactly("item-1", "item-2");
  }

  @Test
  public void createSavesAndReturnsMappedItem() {
    Item input = new Item();
    input.setUuid("item-9");
    input.setName("Monitor");
    input.setDescription("4K");
    input.setType("Display");
    input.setPrice(new BigDecimal("249.99"));

    when(itemRepo.save(any(ItemEntity.class))).thenReturn(itemEntity("item-9", "Monitor"));

    Item created = service.create(input);

    verify(itemRepo).save(any(ItemEntity.class));
    assertThat(created.getUuid()).isEqualTo("item-9");
    assertThat(created.getName()).isEqualTo("Monitor");
    assertThat(created.getPrice()).isEqualByComparingTo("99.99");
  }

  private ItemEntity itemEntity(String uuid, String name) {
    ItemEntity entity = new ItemEntity();
    entity.setUuid(uuid);
    entity.setName(name);
    entity.setDescription("desc-" + uuid);
    entity.setType("hardware");
    entity.setPrice(new BigDecimal("99.99"));
    return entity;
  }
}
