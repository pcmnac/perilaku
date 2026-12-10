# Registration

Three ways to tell a registry about implementations. Use the first two when you can.

## 1. Explicit

```java
registry.registerAll(StandardPricing.class, ExpressPricing.class, WeightPostage.class);
```

Each class must carry `@BehaviorOf`; it is registered for every `@Behavior` interface it implements. To register a class that
has no annotation, or to override one in a test, use `register(domainClass, behaviorInterface, implementation)`.

## 2. Modules (`ServiceLoader`)

Group your registrations in a module and let each jar declare its own.

```java
/** Registration without classpath scanning, listed in META-INF/services. */
public static class ShopModule implements BehaviorModule {
  @Override
  public void register(BehaviorRegistry registry) {
    registry.registerAll(StandardPricing.class, ExpressPricing.class, WeightPostage.class);
  }
}
```

List it in `META-INF/services/com.github.pcmnac.perilaku.BehaviorModule`:

```
com.example.shop.ShopModule
```

and call `registry.registerModules()` (or `Perilaku.registerModules()`) once at start-up. No scanning, so it is cheap and predictable.

## 3. Package scan (optional)

```java
registry.registerAnnotated("com.example.shop");
```

This needs `org.reflections:reflections` on the classpath; perilaku declares it as an optional dependency, so add it yourself:

```xml
<dependency>
  <groupId>org.reflections</groupId>
  <artifactId>reflections</artifactId>
  <version>0.10.2</version>
</dependency>
```

Without it, `registerAnnotated` throws a `BehaviorException` that says what to add. Scanning is convenient but slower at start-up
and depends on class loaders, so prefer 1 or 2 in libraries.

## Registering twice

Registering a second implementation for the same (behavior, domain class) replaces the first. Register at start-up, before the
first `get`, though registering later is safe.
