# Architecture

The library is four small pieces. The registry does the work; everything else is an extension point.

```mermaid
flowchart TB
    subgraph app["Your code"]
      direction LR
      D["Domain objects"]
      I["Implementations<br/>@BehaviorOf"]
    end
    subgraph reg["Registration"]
      direction LR
      M["BehaviorModule<br/>ServiceLoader"]
      S["ClasspathScanner<br/>optional: reflections"]
    end
    subgraph lib["perilaku"]
      direction LR
      P["Perilaku<br/>static facade"]
      R["BehaviorRegistry"]
      IP["InstanceProvider"]
    end
    subgraph prov["Providers"]
      direction LR
      DEF["DefaultInstanceProvider"]
      CDI["CdiInstanceProvider<br/>perilaku-cdi-provider"]
    end
    I --> M
    I --> S
    M --> R
    S --> R
    P --> R
    R --> IP
    IP --> DEF
    IP --> CDI
    D -. "get(object, Behavior)" .-> R
```

## Classes

```mermaid
classDiagram
    class BehaviorRegistry {
      +register(domain, behavior, impl)
      +registerAll(impls...)
      +registerModules()
      +registerAnnotated(package)
      +get(object, behavior) T
      +find(object, behavior) Optional~T~
      +supports(object, behavior) boolean
    }
    class Perilaku {
      +registry() BehaviorRegistry
      +get(object, behavior)
      +register(...)
      +$(object) Enhanced
    }
    class InstanceProvider {
      <<interface>>
      +get(type)
      +get(type, domainObject)
    }
    class DefaultInstanceProvider
    class BehaviorModule {
      <<interface>>
      +register(registry)
    }
    class BehaviorException
    Perilaku ..> BehaviorRegistry : default instance
    BehaviorRegistry --> InstanceProvider
    InstanceProvider <|.. DefaultInstanceProvider
    BehaviorModule ..> BehaviorRegistry
    BehaviorRegistry ..> BehaviorException
```

## A lookup

```mermaid
sequenceDiagram
    participant App as Caller
    participant R as BehaviorRegistry
    participant P as InstanceProvider
    participant B as Behavior instance
    App->>R: get(order, Pricing.class)
    R->>R: resolve implementation<br/>(class, superclasses, interfaces)
    R->>P: get(StandardPricing, order)
    P-->>R: new StandardPricing (constructor or no-arg)
    R->>B: set @Domain fields = order
    R-->>App: Pricing
    App->>B: totalCents()
```

## Design decisions

- **Instance registry, static facade.** State is in `BehaviorRegistry`; `Perilaku` is only a convenience over one default instance
  ([ADR 0005](adr/0005-instance-based-behavior-registry.md)).
- **Thread-safe by construction.** Maps are concurrent, registration uses `computeIfAbsent`, field metadata is cached per class.
  Behavior instances are per call, so they need no synchronization.
- **Zero runtime dependencies.** Hierarchy walking is plain Java. `org.reflections` is optional and only used by
  `registerAnnotated`, behind `ClasspathScanner`, so the core loads without it.
- **Registration is explicit first.** `registerAll` and `BehaviorModule` need no scanning, which suits GraalVM-style
  environments and fast start-up; scanning stays as a convenience.
- **Fail loudly.** Missing behaviors and bad registrations raise `BehaviorException` or `IllegalArgumentException` with the
  types involved in the message.
- **Pluggable creation.** `InstanceProvider` is the only seam to a container. The default is `ServiceLoader`-discovered for
  `Perilaku`; a registry takes one in its constructor.

## Not in scope

Caching of behavior instances, proxies or bytecode generation, AOP, and a built-in container integration beyond the CDI
provider. Keeping it small is the point.
