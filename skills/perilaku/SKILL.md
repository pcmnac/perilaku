---
name: perilaku
description: Attach behaviors to domain objects with perilaku (io.github.pcmnac:perilaku). Use when a Java project depends on perilaku, or when asked to move business rules out of *Service classes and next to the domain object, with @Behavior, @BehaviorOf and a BehaviorRegistry.
---

# perilaku

A behavior is an interface; its implementation is registered for a domain class; `registry.get(order, Pricing.class)` returns an
instance already bound to that order. Java 17+, no runtime dependencies, MIT.

```xml
<dependency>
  <groupId>io.github.pcmnac</groupId>
  <artifactId>perilaku</artifactId>
  <version>0.2.0</version>
</dependency>
```

## The three pieces

```java
@Behavior                       // the capability: an interface
public interface Pricing { long totalCents(); }

@BehaviorOf(Order.class)        // the implementation, for a domain class (or interface)
public class StandardPricing implements Pricing {
  @Domain private Order order;  // the domain object is written here...
  public long totalCents() { return order.lineCents.stream().mapToLong(Long::longValue).sum(); }
}

@BehaviorOf(ExpressOrder.class)
public class ExpressPricing implements Pricing {
  private final Order order;    // ...or passed to a constructor that takes it (can be final)
  public ExpressPricing(Order order) { this.order = order; }
  public long totalCents() { return /* ... */ 0; }
}

BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
registry.registerAll(StandardPricing.class, ExpressPricing.class);
long total = registry.get(order, Pricing.class).totalCents();
```

## Registering

- `registry.registerAll(Impl.class, ...)`: explicit and the best default. Each class needs `@BehaviorOf`.
- `registry.register(domainClass, Behavior.class, Impl.class)`: for classes without the annotation, or to override in a test.
- `BehaviorModule` listed in `META-INF/services/io.github.pcmnac.perilaku.BehaviorModule`, then `registry.registerModules()`.
- `registry.registerAnnotated("com.acme")`: classpath scanning; needs the optional `org.reflections` on the classpath. Prefer the
  other ways (they also work with GraalVM native image configuration).
- `Perilaku.$(order).get(Pricing.class)` is the static facade over one process-wide registry. Use a `BehaviorRegistry` per
  context (tests, tenants, modules) when you can.

## Rules that are easy to get wrong

- **Resolution order:** the object's class, then each superclass (before `Object`), then the interfaces (nearest first). The first
  registration wins, so a specific class beats a general one and a class beats an interface.
- **One implementation per (behavior, domain class).** There is no chaining or composition.
- **A new instance on every `get`.** Nothing is cached or shared; do not keep state in a behavior expecting it to survive.
- **A missing behavior is a runtime `BehaviorException`**, not a compile error. `find` returns an `Optional` and `supports` returns
  a boolean when absence is expected.
- **`@Domain` fields are written by reflection** (`setAccessible`); on a module path, open the package to perilaku. Constructor
  injection avoids this.
- **Behaviors are not Spring or CDI beans by default.** With Spring Boot use `perilaku-spring-boot-starter`; with CDI use
  `perilaku-cdi-provider` so behaviors can `@Inject`. Release order is perilaku, then the CDI provider.
- **Do not use it everywhere.** It suits rules that belong to a domain object. Stateless utilities and orchestration across
  several aggregates stay in services (see the Comparison page).

## More

Documentation: https://pcmnac.github.io/perilaku/ (`llms-full.txt` there has every page in one file). Tested examples:
`src/test/java/io/github/pcmnac/perilaku/examples/ExamplesTest.java` and `examples/shop`.
