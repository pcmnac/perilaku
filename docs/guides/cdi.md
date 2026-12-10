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

With the module on the classpath, `Perilaku` finds it through `ServiceLoader`. With your own registry:

```java
BehaviorRegistry registry = new BehaviorRegistry(new CdiInstanceProvider());
```

## What to know

- **Use a dependent scope.** The registry writes the domain object into a field of the returned instance. A normal-scoped bean
  (`@ApplicationScoped`, `@RequestScoped`) is a shared client proxy, so the field would be set on the proxy, not on a per-call
  object. Leave behaviors `@Dependent` (the default).
- **Constructor injection of the domain object does not apply.** CDI builds the bean; the domain object is injected only
  through `@Domain` fields.
- **A container must be running** (`CDI.current()`), including in tests; the module's tests use Weld SE.
- The old `javax.enterprise` namespace is not supported since 0.2.0 (see its ADR 0005).
