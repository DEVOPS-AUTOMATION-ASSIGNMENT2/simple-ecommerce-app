package com.app.ecommerce;

import org.junit.Test;
import org.modelmapper.ModelMapper;

import static org.assertj.core.api.Assertions.assertThat;

public class SpringBootMonolithApplicationTests {

  @Test
  public void modelMapperBeanCreatesMapper() {
    ModelMapper modelMapper = new SpringBootMonolithApplication().modelMapper();

    assertThat(modelMapper).isNotNull();
  }
}
