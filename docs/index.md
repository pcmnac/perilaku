# perilaku

![perilaku](images/hero.svg)

**perilaku** attaches *behaviors* to your domain objects. A behavior is an interface; its implementation is registered for a
domain class; `registry.get(order, Pricing.class)` returns an instance already bound to that order. The domain object stays the
subject, and logic stops piling up in services that take it as an argument.

> **Status: experiment.** A design experiment from 2016, kept working, tested and documented. It is not published to Maven
> Central and has no plans to grow into a framework. Read it, try it, fork it.

![Anemic model versus behaviors](images/anemic-vs-behaviors.svg)

## 30 seconds

```java
/** A behavior is an interface marked @Behavior. */
@Behavior
public interface Pricing {
  long totalCents();
}
```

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

```java
BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
registry.registerAll(StandardPricing.class, ExpressPricing.class, WeightPostage.class);

Order standard = new Order(List.of(1000L, 2500L));
Order express = new ExpressOrder(List.of(1000L, 2500L));

long a = registry.get(standard, Pricing.class).totalCents(); // 3500
long b = registry.get(express, Pricing.class).totalCents(); // 5000 (ExpressPricing wins)
```

Everything above is compiled and run by the test suite ([`ExamplesTest`](https://github.com/pcmnac/perilaku/blob/main/src/test/java/com/github/pcmnac/perilaku/examples/ExamplesTest.java)).

## Why

In layered projects, domain classes tend to become data holders while the rules live in `*Service` classes that receive them.
Perilaku puts the rule next to the thing it is about, without making the domain class huge:

- **One capability per interface.** `Pricing`, `Shipping`, `Invoice` are separate behaviors, each in its own class.
- **Polymorphism where you want it.** A behavior registered for `Order` also serves `ExpressOrder`, unless `ExpressOrder` has its own.
- **Works on classes, interfaces and records.** Register for an interface and every implementer gets it.
- **No framework.** Zero runtime dependencies, Java 21, plain reflection. Behaviors are ordinary classes you can unit test.
- **Pluggable construction.** Instances come from an `InstanceProvider`; the companion
  [`perilaku-cdi-provider`](https://github.com/pcmnac/perilaku-cdi-provider) builds them with CDI so behaviors can `@Inject`.

## Install

Not published. Build it and use it from your local Maven repository:

```sh
git clone https://github.com/pcmnac/perilaku.git
cd perilaku
./mvnw -B -ntp install
```

```xml
<dependency>
  <groupId>com.github.pcmnac</groupId>
  <artifactId>perilaku</artifactId>
  <version>0.2.0</version>
</dependency>
```

Java 21 or newer. Maven is not needed: use the wrapper.

## Documentation

Start with [Getting started](getting-started.md), then [Concepts](concepts.md) and [Architecture](architecture.md). The guides cover
[registration](guides/registration.md), [constructor injection](guides/constructor-injection.md), [testing](guides/testing.md) and
[CDI](guides/cdi.md). [Comparison](comparison.md) says when not to use it; [FAQ](faq.md) lists the limitations. Source, issues and
installation instructions are on [GitHub](https://github.com/pcmnac/perilaku).
