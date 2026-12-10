package com.github.pcmnac.perilaku.provider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DefaultInstanceProviderTest {

  public static class WithDefaultConstructor {}

  public static class WithoutDefaultConstructor {
    public WithoutDefaultConstructor(String ignored) {}
  }

  private final InstanceProvider provider = new DefaultInstanceProvider();

  @Test
  void createsANewInstanceEachTime() throws Exception {
    Object first = provider.get(WithDefaultConstructor.class);
    Object second = provider.get(WithDefaultConstructor.class);

    assertThat(first).isInstanceOf(WithDefaultConstructor.class);
    assertThat(second).isNotSameAs(first);
  }

  @Test
  void failsWhenThereIsNoDefaultConstructor() {
    assertThatThrownBy(() -> provider.get(WithoutDefaultConstructor.class))
        .isInstanceOf(NoSuchMethodException.class);
  }
}
