package com.github.pcmnac.perilaku;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.pcmnac.perilaku.annotation.Behavior;
import com.github.pcmnac.perilaku.annotation.BehaviorOf;
import com.github.pcmnac.perilaku.annotation.Domain;
import com.github.pcmnac.perilaku.provider.DefaultInstanceProvider;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class BehaviorRegistryTest {

  public static class Item {
    public final String name;

    public Item(String name) {
      this.name = name;
    }
  }

  @Behavior
  public interface Label {
    String label();
  }

  @BehaviorOf(Item.class)
  public static class PlainLabel implements Label {
    @Domain Item item;

    @Override
    public String label() {
      return item.name;
    }
  }

  public static class NotALabel {}

  private static BehaviorRegistry registry() {
    return new BehaviorRegistry(new DefaultInstanceProvider());
  }

  @Test
  void registriesAreIsolatedFromEachOther() {
    BehaviorRegistry first = registry();
    BehaviorRegistry second = registry();
    first.registerAll(PlainLabel.class);

    assertThat(first.get(new Item("a"), Label.class).label()).isEqualTo("a");
    assertThatThrownBy(() -> second.get(new Item("a"), Label.class))
        .isInstanceOf(BehaviorException.class)
        .hasMessage("No implementations found for behavior: " + Label.class);
  }

  @Test
  void registerAllNeedsTheBehaviorOfAnnotation() {
    assertThatThrownBy(() -> registry().registerAll(NotALabel.class))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("not annotated with @BehaviorOf");
  }

  @Test
  void registerRejectsAnImplementationOfAnotherInterface() {
    assertThatThrownBy(() -> registry().register(Item.class, Label.class, NotALabel.class))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("does not implement behavior");
  }

  @Test
  void rejectsANullDomainObject() {
    assertThatThrownBy(() -> registry().get(null, Label.class))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void aProviderFailureIsWrapped() {
    BehaviorRegistry failing =
        new BehaviorRegistry(type -> {
          throw new IllegalStateException("boom");
        });
    failing.registerAll(PlainLabel.class);

    assertThatThrownBy(() -> failing.get(new Item("a"), Label.class))
        .isInstanceOf(BehaviorException.class)
        .hasMessage("Error creating behavior instance")
        .hasRootCauseMessage("boom");
  }

  @Test
  void canBeFilledAndQueriedConcurrently() throws Exception {
    BehaviorRegistry shared = registry();
    ExecutorService pool = Executors.newFixedThreadPool(4);
    try {
      List<Callable<String>> tasks =
          IntStream.range(0, 200)
              .<Callable<String>>mapToObj(i ->
                  () -> {
                    shared.registerAll(PlainLabel.class);
                    return shared.get(new Item("n" + i), Label.class).label();
                  })
              .toList();
      int i = 0;
      for (Future<String> result : pool.invokeAll(tasks)) {
        assertThat(result.get()).isEqualTo("n" + i++);
      }
    } finally {
      pool.shutdownNow();
    }
  }
}
