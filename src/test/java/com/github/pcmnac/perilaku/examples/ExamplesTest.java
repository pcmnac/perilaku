package com.github.pcmnac.perilaku.examples;

import static com.github.pcmnac.perilaku.Perilaku.$;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.pcmnac.perilaku.BehaviorModule;
import com.github.pcmnac.perilaku.BehaviorRegistry;
import com.github.pcmnac.perilaku.annotation.Behavior;
import com.github.pcmnac.perilaku.annotation.BehaviorOf;
import com.github.pcmnac.perilaku.annotation.Domain;
import com.github.pcmnac.perilaku.provider.DefaultInstanceProvider;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The code samples used in the documentation. Each region between {@code [start:name]} and {@code
 * [end:name]} markers is quoted in the docs, so they are compiled and run with the build.
 */
class ExamplesTest {

  // [start:domain]
  /** A plain domain class: data and invariants only, no pricing or shipping logic. */
  public static class Order {
    public final List<Long> lineCents;

    public Order(List<Long> lineCents) {
      this.lineCents = List.copyOf(lineCents);
    }
  }

  public static class ExpressOrder extends Order {
    public ExpressOrder(List<Long> lineCents) {
      super(lineCents);
    }
  }

  // [end:domain]

  // [start:behavior]
  /** A behavior is an interface marked @Behavior. */
  @Behavior
  public interface Pricing {
    long totalCents();
  }

  // [end:behavior]

  // [start:implementation]
  /** Its implementation is bound to a domain class; the order is injected into the field. */
  @BehaviorOf(Order.class)
  public static class StandardPricing implements Pricing {
    @Domain private Order order;

    @Override
    public long totalCents() {
      return order.lineCents.stream().mapToLong(Long::longValue).sum();
    }
  }

  /** A more specific implementation wins for the subclass. */
  @BehaviorOf(ExpressOrder.class)
  public static class ExpressPricing implements Pricing {
    private final Order order; // constructor injection: no @Domain field, can be final

    public ExpressPricing(Order order) {
      this.order = order;
    }

    @Override
    public long totalCents() {
      return order.lineCents.stream().mapToLong(Long::longValue).sum() + 1500;
    }
  }

  // [end:implementation]

  // [start:interface-domain]
  public interface Shippable {
    double weightKg();
  }

  public record Parcel(double weightKg) implements Shippable {}

  public record Letter() implements Shippable {
    @Override
    public double weightKg() {
      return 0.02;
    }
  }

  @Behavior
  public interface Postage {
    long cents();
  }

  /** Registered for an interface: applies to every implementer, records included. */
  @BehaviorOf(Shippable.class)
  public static class WeightPostage implements Postage {
    private final Shippable item;

    public WeightPostage(Shippable item) {
      this.item = item;
    }

    @Override
    public long cents() {
      return Math.round(item.weightKg() * 400);
    }
  }

  // [end:interface-domain]

  // [start:module]
  /** Registration without classpath scanning, listed in META-INF/services. */
  public static class ShopModule implements BehaviorModule {
    @Override
    public void register(BehaviorRegistry registry) {
      registry.registerAll(StandardPricing.class, ExpressPricing.class, WeightPostage.class);
    }
  }

  // [end:module]

  @Test
  void quickStart() {
    // [start:usage]
    BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
    registry.registerAll(StandardPricing.class, ExpressPricing.class, WeightPostage.class);

    Order standard = new Order(List.of(1000L, 2500L));
    Order express = new ExpressOrder(List.of(1000L, 2500L));

    long a = registry.get(standard, Pricing.class).totalCents(); // 3500
    long b = registry.get(express, Pricing.class).totalCents(); // 5000 (ExpressPricing wins)
    // [end:usage]
    assertThat(a).isEqualTo(3500);
    assertThat(b).isEqualTo(5000);
  }

  @Test
  void staticFacade() {
    // [start:facade]
    // Perilaku is a process-wide facade over one default registry.
    com.github.pcmnac.perilaku.Perilaku.registerAll(StandardPricing.class);
    long total = $(new Order(List.of(100L, 200L))).get(Pricing.class).totalCents(); // 300
    // [end:facade]
    assertThat(total).isEqualTo(300);
  }

  @Test
  void interfaceDomainsAndRecords() {
    BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
    registry.registerAll(WeightPostage.class);

    assertThat(registry.get(new Parcel(2.5), Postage.class).cents()).isEqualTo(1000);
    assertThat(registry.get(new Letter(), Postage.class).cents()).isEqualTo(8);
  }

  @Test
  void optionalBehaviors() {
    BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
    registry.registerAll(WeightPostage.class);

    // [start:optional]
    boolean can = registry.supports("not shippable", Postage.class); // false
    var postage = registry.find(new Parcel(1), Postage.class); // Optional<Postage>
    // [end:optional]
    assertThat(can).isFalse();
    assertThat(postage).isPresent();
  }

  @Test
  void testingWithAnIsolatedRegistryAndAFake() {
    // [start:testing]
    BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
    registry.register(Order.class, Pricing.class, FixedPricing.class); // a fake for this test only

    assertThat(registry.get(new Order(List.of()), Pricing.class).totalCents()).isEqualTo(42);
    // [end:testing]
  }

  public static class FixedPricing implements Pricing {
    @Override
    public long totalCents() {
      return 42;
    }
  }
}
