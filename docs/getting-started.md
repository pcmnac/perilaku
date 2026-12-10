# Getting started

You need Java 21+. perilaku is not on Maven Central, so install it locally first (see the [README](https://github.com/pcmnac/perilaku#install)).

## 1. A domain class

Keep it about data and invariants.

```java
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
```

## 2. A behavior

A capability the domain object can be asked for: an interface marked `@Behavior`.

```java
/** A behavior is an interface marked @Behavior. */
@Behavior
public interface Pricing {
  long totalCents();
}
```

## 3. An implementation

A class marked `@BehaviorOf(DomainClass)` that implements the behavior. The domain object arrives in a field marked `@Domain`
or through the constructor ([both styles](guides/constructor-injection.md)).

```java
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
```

## 4. Register and use

```java
BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
registry.registerAll(StandardPricing.class, ExpressPricing.class, WeightPostage.class);

Order standard = new Order(List.of(1000L, 2500L));
Order express = new ExpressOrder(List.of(1000L, 2500L));

long a = registry.get(standard, Pricing.class).totalCents(); // 3500
long b = registry.get(express, Pricing.class).totalCents(); // 5000 (ExpressPricing wins)
```

Each `get` creates a **new** behavior instance bound to the object you passed. The most specific registered class wins:
`ExpressOrder` gets `ExpressPricing`, a plain `Order` gets `StandardPricing`.

## The static shortcut

If one registry per process is enough, `Perilaku` wraps a default one and offers the `$` helper:

```java
// Perilaku is a process-wide facade over one default registry.
com.github.pcmnac.perilaku.Perilaku.registerAll(StandardPricing.class);
long total = $(new Order(List.of(100L, 200L))).get(Pricing.class).totalCents(); // 300
```

Prefer your own `BehaviorRegistry` in libraries and tests: it is isolated, the facade is global.

## Registering without scanning

`registerAll(A.class, B.class)` is explicit. For modules, `ServiceLoader` and the optional package scan, see
[Registration](guides/registration.md).

## Next

[Concepts](concepts.md) explains the model; [Architecture](architecture.md) shows how a lookup works.
