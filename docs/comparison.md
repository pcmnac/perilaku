# Comparison and when to use it

An honest look. perilaku is small and young; sometimes something else is simply better.

![Anemic model versus behaviors](images/anemic-vs-behaviors.svg)

| Approach | Good at | Where perilaku differs |
|---|---|---|
| **Services taking a data object** | Simple, familiar, easy to inject | Logic is found by service name, not from the object; a subclass needs `instanceof` or a strategy map. perilaku resolves by the object's type. |
| **Methods on the domain class** | Maximum cohesion, no framework | The class grows with every capability and needs its collaborators. perilaku keeps capabilities separate and swappable. |
| **Interface default methods / mixins** | Compile-time, no reflection | Default methods cannot hold collaborators or be replaced per context; perilaku implementations can, and a registry can change them in tests. |
| **Visitor / double dispatch** | Type-safe over closed hierarchies | Adding a behavior touches the hierarchy; perilaku adds one class. |
| **DCI (roles and contexts)** | Explicit use-case contexts | perilaku has capabilities per type, not role assignment per use case; it is the simpler cousin. |
| **Dependency injection of strategies** | Container-managed lifecycle | Strategies are chosen by you; perilaku chooses by the domain object's runtime type. |

## Use it when

- you have a domain hierarchy where behavior varies by subtype and you would otherwise grow `instanceof` chains or strategy maps,
- you want logic out of the entity but still reached from the entity (`$(order).get(...)`),
- you like to unit test each capability in isolation and swap it in tests.

## Prefer something else when

- a service with a plain method is enough: do not add indirection for one implementation,
- you need compile-time checking that every domain type has a behavior (perilaku checks at call time),
- you cannot afford reflection at runtime, or need a framework-grade lifecycle,
- you need a mature library with a long support history: this one is an early 0.x release maintained by one person.
