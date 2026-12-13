<p align="center"><img src="docs/images/hero.svg" alt="perilaku: rich domain objects for layered Java" width="100%"></p>

[![CI](https://github.com/pcmnac/perilaku/actions/workflows/ci.yml/badge.svg)](https://github.com/pcmnac/perilaku/actions/workflows/ci.yml)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.pcmnac/perilaku)](https://central.sonatype.com/artifact/io.github.pcmnac/perilaku)
[![OpenSSF Scorecard](https://api.securityscorecards.dev/projects/github.com/pcmnac/perilaku/badge)](https://scorecard.dev/viewer/?uri=github.com/pcmnac/perilaku)
[![OpenSSF Best Practices](https://www.bestpractices.dev/projects/18095/badge)](https://www.bestpractices.dev/projects/18095)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Java 17+](https://img.shields.io/badge/java-17%2B-blue.svg)
![Runtime dependencies](https://img.shields.io/badge/runtime%20dependencies-0-brightgreen.svg)

**perilaku** attaches *behaviors* to your domain objects. A behavior is an interface; its implementation is registered for a
domain class; `registry.get(order, Pricing.class)` returns an instance already bound to that order. The domain object stays the
subject, and logic stops piling up in services that take it as an argument.

> **Status: stable (1.0).** A small library with a design that dates from 2016, tested and documented, on Maven Central. It follows
> [Semantic Versioning](https://semver.org/) and it is not meant to grow into a framework.

![Anemic model versus behaviors](docs/images/anemic-vs-behaviors.svg)

## 30 seconds

```java
/** A behavior is an interface marked @Behavior. */
@Behavior
public interface Pricing {
  long totalCents();
}
```

```java
/** Its implementation is bound to a domain class; the order is injected into the field. */
@BehaviorOf(Order.class)
public static class StandardPricing implements Pricing {
  @Domain private Order order;

  @Override
  public long totalCents() {
    return order.lineCents.stream().mapToLong(Long::longValue).sum();
  }
}

/** A more specific implementation wins for the subclass. */
@BehaviorOf(ExpressOrder.class)
public static class ExpressPricing implements Pricing {
  private final Order order; // constructor injection: no @Domain field, can be final

  public ExpressPricing(Order order) {
    this.order = order;
  }

  @Override
  public long totalCents() {
    return order.lineCents.stream().mapToLong(Long::longValue).sum() + 1500;
  }
}
```

```java
BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
registry.registerAll(StandardPricing.class, ExpressPricing.class, WeightPostage.class);

Order standard = new Order(List.of(1000L, 2500L));
Order express = new ExpressOrder(List.of(1000L, 2500L));

long a = registry.get(standard, Pricing.class).totalCents(); // 3500
long b = registry.get(express, Pricing.class).totalCents(); // 5000 (ExpressPricing wins)
```

Everything above is compiled and run by the test suite ([`ExamplesTest`](src/test/java/io/github/pcmnac/perilaku/examples/ExamplesTest.java)).

## Why

In layered projects, domain classes tend to become data holders while the rules live in `*Service` classes that receive them.
Perilaku puts the rule next to the thing it is about, without making the domain class huge:

- **One capability per interface.** `Pricing`, `Shipping`, `Invoice` are separate behaviors, each in its own class.
- **Polymorphism where you want it.** A behavior registered for `Order` also serves `ExpressOrder`, unless `ExpressOrder` has its own.
- **Works on classes, interfaces and records.** Register for an interface and every implementer gets it.
- **No framework.** Zero runtime dependencies, Java 17+, plain reflection. Behaviors are ordinary classes you can unit test.
- **Pluggable construction.** Instances come from an `InstanceProvider`; the companion
  [`perilaku-cdi-provider`](https://github.com/pcmnac/perilaku-cdi-provider) builds them with CDI so behaviors can `@Inject`.

## Install

On Maven Central:

```xml
<dependency>
  <groupId>io.github.pcmnac</groupId>
  <artifactId>perilaku</artifactId>
  <version>1.0.0</version>
</dependency>
```

```groovy
implementation 'io.github.pcmnac:perilaku:1.0.0'
```

Java 17 or newer. To build from source use the wrapper: `./mvnw -B -ntp verify`.

## Documentation

The same documentation is published at **https://pcmnac.github.io/perilaku/**.

| | |
|---|---|
| [Getting started](docs/getting-started.md) | From zero to a working behavior |
| [Concepts](docs/concepts.md) | Domain object, behavior, implementation, registry, resolution order |
| [Architecture](docs/architecture.md) | Components, class and sequence diagrams, design decisions |
| [Guides](docs/guides/) | [Testing](docs/guides/testing.md), [registration without scanning](docs/guides/registration.md), [constructor injection](docs/guides/constructor-injection.md), [CDI](docs/guides/cdi.md), [JPA and Hibernate](docs/guides/jpa.md), [Spring Boot](docs/guides/spring.md) |
| [Example](examples/shop) | The same shop written with services and with behaviors, tested to give identical answers |
| [Comparison](docs/comparison.md) | When to use it, and when plain services or other patterns are better |
| [FAQ and limitations](docs/faq.md) | Thread safety, performance, what it does not do |
| [Decisions (ADRs)](docs/adr/README.md) | Why the build and the code look the way they do |

Using an AI assistant? See [Use with AI assistants](docs/ai.md) and the [agent skill](skills/perilaku/SKILL.md). For contributors: [CONTRIBUTING.md](CONTRIBUTING.md) and [AGENTS.md](AGENTS.md) (for coding agents).

## The name

*Perilaku* is the Indonesian and Malay word for "behavior", which is what the library is about.

The project started in 2016 as **prilaku**, a name the author got by looking up "behavior" in Google Translate. The translation was
probably a slip, so in December 2026 it was renamed to the correct spelling. The old name only survives in the git history of
the repository and in the old repository URL, which GitHub redirects.

## Security and supply chain

Every dependency and plugin is pinned to an exact version, the Maven wrapper is checksum-verified, the build is reproducible,
and CI (read-only permissions, actions pinned by SHA, CodeQL, dependency review) never publishes anything. Details in
[ADR 0001](docs/adr/0001-exact-versions-and-enforcer.md) and [ADR 0004](docs/adr/0004-ci-and-security-scanning.md).
Report vulnerabilities as described in [SECURITY.md](SECURITY.md).

## License

[MIT License](LICENSE). See also the [Code of Conduct](CODE_OF_CONDUCT.md).
