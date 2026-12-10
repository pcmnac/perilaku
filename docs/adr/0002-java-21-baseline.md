# 0002: Java 21 baseline and reflections 0.10.2

- Status: Superseded by 0008 (the Java baseline; reflections 0.10.2 stands)
- Date: 2026-12-09

## Context
The project targeted Java 1.6 and `reflections` 0.9.10, which pulled Guava transitively. The artifact is not on Maven Central, so no
external consumers are known (PR #1). JUnit 6 for the tests needs Java 17 or newer.

## Decision
Set `maven.compiler.release` to 21 and use `reflections` 0.10.2. The code now uses `java.util.function.Predicate` instead of Guava's,
`getDeclaredConstructor().newInstance()` instead of `Class.newInstance()`, and `java.lang.System.Logger` (DEBUG) instead of `System.out`.

## Consequences
- Consumers need Java 21. Guava is no longer on the classpath through this library. The public API is unchanged.
- To support older JVMs, lower `maven.compiler.release`; the tests would still need Java 17.
