# FAQ and limitations

**Is it thread-safe?** The registry is: you can register and query from several threads. Behavior instances are created per call;
whether *your* behavior is thread-safe depends on what it does, but a fresh instance is not shared.

**What does a `get` cost?** One map lookup per class in the hierarchy, one instance creation (a constructor call, plus a reflective
field write per `@Domain` field; the fields are cached per class). Not measured formally; do not call it in a hot loop without
measuring for your case.

**Why is the behavior a new object every time?** So it can hold the domain object without sharing state. If you need caching,
cache the result in your code.

**Can a behavior call another behavior?** Yes: take the registry (or use `Perilaku`) and ask for it with the same domain object.

**Can I register the same behavior for two unrelated classes?** Yes: use two `@BehaviorOf` classes, or `register(...)` twice
with the same implementation class.

**What if two interfaces of an object have implementations?** The class chain is searched first; then the interfaces, breadth-first from the object's class. Register for
the class when you want to be explicit.

**Does it work with records, sealed types, enums?** Records and interfaces yes; any class works. Behaviors are keyed by the
object's runtime class and its supertypes.

**GraalVM native image?** Not tested. Reflection (constructors, `@Domain` fields) needs native-image configuration; use
`registerAll`/modules rather than scanning.

**Why is it not on Maven Central?** It is an experiment and the author does not plan to maintain a release train.

## Limitations

- Lookup happens at runtime; a missing behavior is a `BehaviorException` at the call, not a compile error.
- `@Domain` fields are written with reflection (`setAccessible`); on a module path, open the package to perilaku.
- One implementation per (behavior, domain class); there is no composition or chaining of implementations.
- No instance caching, no AOP, no generated code.
