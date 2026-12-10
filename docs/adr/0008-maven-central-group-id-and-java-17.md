# 0008: io.github.pcmnac group id and a Java 17 baseline

- Status: Accepted
- Date: 2026-12-10

## Context
Maven Central only accepts group ids whose namespace the publisher can prove. For a GitHub account that is `io.github.<user>`;
`com.github.pcmnac` cannot be verified. Nothing was ever published, so changing it costs nothing now. The code also needed
nothing newer than Java 17, and most Java projects in use today still run on 17.

## Decision
- Group id and package: `io.github.pcmnac` (`io.github.pcmnac:perilaku`, `io.github.pcmnac.perilaku`).
- `maven.compiler.release` 17 (the compiler checks the API against Java 17 even when building on 21), the enforcer requires Java 17+,
  and CI builds and tests on 17 and 21.

## Consequences
- Source incompatible with the unpublished 0.2.0 builds (package rename); there were no releases.
- Supersedes the baseline of ADR 0002.
- Publishing to Maven Central is now possible once the namespace is verified (still not planned).
