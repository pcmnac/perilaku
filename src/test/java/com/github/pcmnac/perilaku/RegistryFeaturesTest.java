package com.github.pcmnac.perilaku;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.pcmnac.perilaku.annotation.Behavior;
import com.github.pcmnac.perilaku.annotation.BehaviorOf;
import com.github.pcmnac.perilaku.annotation.Domain;
import com.github.pcmnac.perilaku.provider.DefaultInstanceProvider;
import org.junit.jupiter.api.Test;

class RegistryFeaturesTest {

  public interface Priced {
    long cents();
  }

  public record Book(String title, long cents) implements Priced {}

  public record Pen(long cents) implements Priced {}

  @Behavior
  public interface Taxed {
    long withTax();
  }

  /** Constructor injection: immutable, no @Domain field. */
  @BehaviorOf(Priced.class)
  public static class FlatTax implements Taxed {
    private final Priced item;

    public FlatTax(Priced item) {
      this.item = item;
    }

    @Override
    public long withTax() {
      return item.cents() * 120 / 100;
    }
  }

  @BehaviorOf(Book.class)
  public static class BookTax implements Taxed {
    @Domain private Book book;

    @Override
    public long withTax() {
      return book.cents();
    }
  }

  @Behavior
  public interface Hello {
    String hello();
  }

  public static class TestModule implements BehaviorModule {
    @Override
    public void register(BehaviorRegistry registry) {
      registry.register(Pen.class, Hello.class, PenHello.class);
    }
  }

  public static class PenHello implements Hello {
    @Override
    public String hello() {
      return "pen";
    }
  }

  private static BehaviorRegistry registry() {
    BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
    registry.registerAll(FlatTax.class, BookTax.class);
    return registry;
  }

  @Test
  void aBehaviorOfAnInterfaceAppliesToItsImplementersIncludingRecords() {
    assertThat(registry().get(new Pen(1000), Taxed.class).withTax()).isEqualTo(1200);
  }

  @Test
  void aClassImplementationBeatsAnInterfaceOne() {
    assertThat(registry().get(new Book("x", 1000), Taxed.class).withTax()).isEqualTo(1000);
  }

  @Test
  void findAndSupportsDoNotThrow() {
    BehaviorRegistry registry = registry();
    assertThat(registry.supports(new Pen(1), Taxed.class)).isTrue();
    assertThat(registry.supports("a string", Taxed.class)).isFalse();
    assertThat(registry.find("a string", Taxed.class)).isEmpty();
    assertThat(registry.find(new Pen(100), Taxed.class))
        .get()
        .extracting(Taxed::withTax)
        .isEqualTo(120L);
  }

  @Test
  void modulesRegisterWithoutScanning() {
    BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
    registry.registerModules();
    assertThat(registry.get(new Pen(1), Hello.class).hello()).isEqualTo("pen");
  }
}
