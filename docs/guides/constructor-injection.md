# Injecting the domain object

Two styles. `DefaultInstanceProvider` supports both; they can be mixed.

## Constructor (recommended)

If the implementation has a public constructor with a single parameter that accepts the domain object, it is used. The field can
be `final`, and the behavior is immutable.

```java
@BehaviorOf(Order.class)
public class ExpressPricing implements Pricing {
  private final Order order;

  public ExpressPricing(Order order) {
    this.order = order;
  }
  // ...
}
```

The parameter type may be a supertype or an interface, so `Shippable` in the [interface example](../concepts.md) works for
every implementer, records included.

## `@Domain` field

Needs only a no-argument constructor. The field can have any visibility and is set after construction; it cannot be `final`.

```java
@BehaviorOf(Order.class)
public class StandardPricing implements Pricing {
  @Domain private Order order;
  // ...
}
```

## Rules

- If both a matching one-argument constructor and a no-argument one exist, the one-argument constructor wins.
- Every `@Domain` field in the class and its superclasses is set, even when a constructor already received the object.
- Other providers (for example CDI) decide how the instance is built; see the [CDI guide](cdi.md) for what that changes.
