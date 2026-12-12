---
description: "What perilaku instantiates, how registration and scanning are trusted, and the supply-chain controls of the project."
---

# Security

## What perilaku does and does not do

perilaku creates objects by reflection: it calls a constructor of a class **you registered** (or that the optional classpath scan
found) and sets the `@Domain` field. It opens no network connection and no file, and it does not read configuration. What runs is the
code of your behaviors, so the trust boundary is the set of classes on your classpath.

## Registration and scanning

- `register(...)` and `registerAll(...)` take classes you name: nothing else is instantiated.
- `registerAnnotated(package)` scans the classpath for `@BehaviorOf` classes under that package (it needs the optional
  `org.reflections` dependency). Scan only packages you own; a class on the classpath with that annotation becomes a behavior.
- `BehaviorModule` implementations are loaded with `ServiceLoader`, so any jar on the classpath can contribute registrations.
  Treat the classpath as trusted code, as with any `ServiceLoader` use.

## Domain objects and proxies

A behavior receives the domain object it is bound to and can read and change it. Do not bind behaviors to objects from untrusted
input without validating them first. See [JPA and Hibernate](guides/jpa.md) for the proxy caveat.

## Supply chain

The core has no runtime dependencies. Every dependency and Maven plugin has an exact version and the enforcer bans ranges. The Maven
wrapper is verified by SHA-256. Workflows are pinned by commit SHA, CodeQL and dependency review run in CI, and releases are signed
(fingerprint in [SECURITY.md](https://github.com/pcmnac/perilaku/blob/main/SECURITY.md)). See
[ADR 0001](adr/0001-exact-versions-and-enforcer.md) and [ADR 0004](adr/0004-ci-and-security-scanning.md).

## Reporting a vulnerability

Privately, through [GitHub security advisories](https://github.com/pcmnac/perilaku/security/advisories/new). See
[SECURITY.md](https://github.com/pcmnac/perilaku/blob/main/SECURITY.md).
