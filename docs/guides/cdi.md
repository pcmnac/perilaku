# Using CDI

[`perilaku-cdi-provider`](https://github.com/pcmnac/perilaku-cdi-provider) is an `InstanceProvider` that asks the CDI container
for behavior instances, so behaviors can use `@Inject`, producers and qualifiers. It targets CDI 4.1 (`jakarta.enterprise`) and needs
`perilaku` 0.2.0. Neither is published; install both locally.

```java
@BehaviorOf(Order.class)
public class StandardPricing implements Pricing {
  @Inject TaxTable taxes;          // from the container
  @Domain private Order order;     // from perilaku

  @Override
  public long totalCents() {
    return taxes.apply(order.lineCents.stream().mapToLong(Long::longValue).sum());
  }
}
```

## Automatic registration (CDI extension)

The module ships a portable CDI extension. It finds every `@BehaviorOf` class during bean discovery and produces a
`BehaviorRegistry` bean that builds behaviors through CDI, so there is nothing to register by hand:

```java
@Inject BehaviorRegistry registry;

long total = registry.get(order, Pricing.class).totalCents();
```

Behavior classes without a scope become `@Dependent` automatically. A behavior with a normal scope fails deployment with a message
that says why (see below).

## Manual use

Without the extension's discovery (or outside a container-managed class), build a registry yourself:

```java
BehaviorRegistry registry = new BehaviorRegistry(new CdiInstanceProvider());
registry.registerAll(StandardPricing.class);
```

With the module on the classpath, the static `Perilaku` facade also finds the provider through `ServiceLoader`. Note that it is a
different registry from the injected one.

## What to know

- **Behaviors must be `@Dependent`.** The registry writes the domain object into a field of the returned instance. A normal-scoped bean
  (`@ApplicationScoped`, `@RequestScoped`) is a shared client proxy, so the field would land on the proxy, not on a per-call object.
  The extension rejects such classes at deployment.
- **Constructor injection of the domain object does not apply.** CDI builds the bean; the domain object is injected only
  through `@Domain` fields.
- **A container must be running** (`CDI.current()`), including in tests; the module's tests use Weld SE.
- The old `javax.enterprise` namespace is not supported since 0.2.0.
