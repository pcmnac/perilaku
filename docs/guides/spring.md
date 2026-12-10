# Spring Boot

[`perilaku-spring-boot-starter`](https://github.com/pcmnac/perilaku-spring-boot-starter) is a Spring Boot 4 auto-configuration. Add it, mark
your behaviors with `@BehaviorOf`, and inject a `BehaviorRegistry`. It is not published: install the library and the starter locally
(see its README).

```java
@BehaviorOf(Order.class)
public class TaxedPricing implements Pricing {
  private final Order order;             // domain object, through the constructor
  @Autowired private TaxTable taxes;     // a Spring bean

  public TaxedPricing(Order order) {
    this.order = order;
  }

  @Override
  public long totalCents() {
    return taxes.apply(order.cents);
  }
}

@Service
class Checkout {
  private final BehaviorRegistry registry;

  Checkout(BehaviorRegistry registry) {
    this.registry = registry;
  }

  long total(Order order) {
    return registry.get(order, Pricing.class).totalCents();
  }
}
```

## What happens

- A `BehaviorRegistry` bean is created, backed by `SpringInstanceProvider`, and filled with every `@BehaviorOf` class found in your
  application packages (or in `perilaku.base-packages`) plus any `BehaviorModule`.
- Each `get` builds a new behavior with Spring: other beans are injected by constructor or `@Autowired`. The behavior is **not** a Spring
  bean: it has no scope and no destroy callbacks, because it belongs to the caller that asked for it.
- A class with a constructor that takes only the domain object uses it and gets its beans through fields; otherwise Spring chooses the
  constructor and the domain object arrives in a `@Domain` field.

## Settings

| Property | Default | Meaning |
|---|---|---|
| `perilaku.enabled` | `true` | Turn the auto-configuration off |
| `perilaku.base-packages` | application packages | Packages scanned for `@BehaviorOf` |

Define your own `BehaviorRegistry` or `InstanceProvider` bean and the auto-configuration backs off.

## Tested

Spring Boot 4.2.0 (the build version), 4.1.3 and 4.0.10 (CI legs), on Java 17 and 21, with `ApplicationContextRunner`, a real
`SpringApplication` and a servlet application that answers HTTP requests. Spring Boot 3.x is not supported: the starter targets 4.x.
