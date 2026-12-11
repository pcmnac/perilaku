# FAQ and limitations

**Is it thread-safe?** The registry is: you can register and query from several threads. Behavior instances are created per call;
whether *your* behavior is thread-safe depends on what it does, but a fresh instance is not shared.

**What does a `get` cost?** Tens of nanoseconds. Measured with JMH (`benchmarks/`, one fork, 5 measured iterations) on a shared 4-core
laptop with JDK 25, after caching constructor lookups:

| Benchmark | Time per call |
|---|---|
| `get` with constructor injection | about 45 ns |
| `get` with a `@Domain` field | about 57 ns |
| `get`, implementation two superclasses up | about 63 ns |

A plain `new` is under 1 ns (the JIT removes it), so treat the table as the price of one lookup, one instance creation and a reflective
write, not as a comparison with `new`. Two runs of the same code differed by more than 20% on that machine, so read these as an order of
magnitude, and run `benchmarks/run.sh` on your own hardware. Even at 100 ns a call, a million calls cost 0.1 s.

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

**Where do I get it?** Maven Central: `io.github.pcmnac:perilaku`. Releases are tagged `vX.Y.Z` and built by the `release` workflow; see CONTRIBUTING.md.

## Limitations

- Lookup happens at runtime; a missing behavior is a `BehaviorException` at the call, not a compile error.
- `@Domain` fields are written with reflection (`setAccessible`); on a module path, open the package to perilaku.
- One implementation per (behavior, domain class); there is no composition or chaining of implementations.
- No instance caching, no AOP, no generated code.
