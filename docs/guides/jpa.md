# JPA and Hibernate

Entities are ordinary classes, so behaviors work on them: register a behavior for `Order` and `registry.get(order, Pricing.class)`
works on an entity you loaded. The integration test in `integration-tests/jpa` runs this against Hibernate 7 and H2 on every build.

```java
@BehaviorOf(Order.class)
public class StandardPricing implements Pricing {
  private final Order order;

  public StandardPricing(Order order) {
    this.order = order;
  }
  // ...
}
```

## Proxies

For lazy references (`session.getReference(...)`) Hibernate returns a generated **subclass** of your entity. perilaku looks up the
class chain, so a proxy of `Order` resolves the behavior registered for `Order`. The behavior sees the proxy and loads the data when
it touches a field, so use it inside the session (or the transaction) that created the reference.

## The one trap: a base-typed proxy of a subclass row

If `ExpressOrder` extends `Order` and you ask for a reference typed as `Order`, Hibernate does not know the row is an
`ExpressOrder` yet, so it hands out a proxy of `Order`. The lookup then finds the behavior for `Order`, not `ExpressOrder`.

```java
Order proxy = session.getReference(Order.class, expressId);
registry.get(proxy, Pricing.class);                       // StandardPricing: the base class behavior
registry.get(Hibernate.unproxy(proxy), Pricing.class);    // ExpressPricing: the real class
```

This is how Hibernate proxies work; perilaku cannot see the subclass without loading the entity. When behavior depends on the subtype,
load the entity (`session.find`) or unproxy it first. Both cases are covered by `JpaProxyTest`.

## What not to do

- Do not make behaviors entities or give them JPA annotations; they are created per call and hold no state.
- Do not keep a behavior instance across sessions: it holds the entity (or proxy) it was created for.
