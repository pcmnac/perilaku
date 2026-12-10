# Testing

## Test a behavior on its own

A behavior is a normal class. Build it and call it; no registry needed.

```java
Pricing pricing = new ExpressPricing(new ExpressOrder(List.of(1000L)));
assertThat(pricing.totalCents()).isEqualTo(2500);
```

## Test code that uses behaviors

Give the code under test an isolated `BehaviorRegistry` with a fake, so tests do not touch the global `Perilaku` state or each other.

```java
BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
registry.register(Order.class, Pricing.class, FixedPricing.class); // a fake for this test only

assertThat(registry.get(new Order(List.of()), Pricing.class).totalCents()).isEqualTo(42);
```

`FixedPricing` is a two-line `Pricing` that returns 42 (see `ExamplesTest`).

If your production code calls `Perilaku` directly, move to injecting a `BehaviorRegistry` (or a function from object to behavior);
a static, process-wide registry is the main thing that makes such code hard to test.

## Test the wiring

One test per module that registers it and asks for each behavior catches missing `@BehaviorOf` annotations and typos early:

```java
BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
registry.registerModules();
assertThat(registry.supports(new Order(List.of()), Pricing.class)).isTrue();
```
