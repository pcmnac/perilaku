# Concepts

| Term | What it is | In code |
|---|---|---|
| **Domain object** | Any object: a class, a subclass, a record, an implementer of an interface. | your classes |
| **Behavior** | A capability, written as an interface. | `@Behavior interface Pricing` |
| **Implementation** | The code of a behavior for one domain class or interface. | `@BehaviorOf(Order.class) class StandardPricing implements Pricing` |
| **Registry** | Knows which implementation serves which (behavior, domain class) pair, and builds instances. | `BehaviorRegistry` (or the static `Perilaku`) |
| **Instance provider** | Creates the implementation object. | `InstanceProvider`, `DefaultInstanceProvider`, `CdiInstanceProvider` |

## Binding

`registry.get(order, Pricing.class)`:

1. finds the implementation for `order`'s class (rules below),
2. creates it through the instance provider (constructor injection if it has a constructor taking the domain object),
3. writes the domain object into every `@Domain` field,
4. returns it. The instance belongs to that call; nothing is cached or shared.

## Resolution order

For a domain object of class `C`, the registry looks for an implementation registered for, in this order:

1. `C`, then each superclass of `C` (stopping before `Object`),
2. then the interfaces of `C` and of its superclasses, nearest first.

The first match wins, so a specific class always beats a general one, and a class beats an interface.

```mermaid
flowchart TD
    A["get domainObject, Behavior"] --> B{"Behavior has<br/>any registration?"}
    B -- no --> X["BehaviorException:<br/>no implementations for behavior"]
    B -- yes --> C["C = domainObject class"]
    C --> D{"implementation<br/>registered for C?"}
    D -- yes --> H["create and bind"]
    D -- no --> E{"superclass below<br/>Object?"}
    E -- yes --> F["C = superclass"] --> D
    E -- no --> G{"implementation for one<br/>of its interfaces?"}
    G -- yes --> H
    G -- no --> Y["BehaviorException:<br/>no implementation for domain"]
```

`supports(object, Behavior.class)` and `find(object, Behavior.class)` do the same lookup without throwing.

## What a behavior may do

Anything a normal class does. It can read the domain object, call other behaviors of the same object
(`registry.get(order, Shipping.class)`), or use collaborators you give it through the constructor or a container.
It should not keep state between calls: a new instance is made each time.

## Errors

All failures are `BehaviorException` (a `RuntimeException`): missing behavior, missing implementation for the domain type, or
a provider/constructor failure (the cause is attached). Registering a class that does not implement the interface, or
`registerAll` with a class lacking `@BehaviorOf`, throws `IllegalArgumentException`.
