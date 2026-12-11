# 0011: Release to Maven Central from a tag, with a manual publish step

- Status: Accepted
- Date: 2026-12-11

## Context
The library and its companions are meant to be used from Maven and Gradle without building from source. Central requires sources,
javadoc and signatures, and a published version can never be changed or deleted.

## Decision
A `release` profile adds the sources and javadoc jars, GPG signing and the `central-publishing-maven-plugin`. A tag `vX.Y.Z`
triggers the `release` workflow, which uploads the bundle but leaves `autoPublish` off, so a human presses Publish in the portal.
Secrets live in a protected GitHub environment named `release`.

## Consequences
- One human check before anything becomes permanent.
- Companions (`perilaku-cdi-provider`, `perilaku-spring-boot-starter`) can drop the build-from-source step once perilaku is published.
