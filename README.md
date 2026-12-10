# prilaku

An attempt to use real OO in layered Java projects.

In layered projects, domain classes usually end up as data holders while the logic lives in services that receive them.
Prilaku keeps the domain object as the subject and attaches **behaviors** to it: a behavior is an interface, its
implementation is registered for a domain class, and `$(domainObject).get(Behavior.class)` returns an instance of that
implementation already bound to the domain object.

> **Status: experiment.** This is a design experiment from 2016, kept working and documented but with no plans to publish it
> to Maven Central or to grow it into a framework. Use it to read, learn from or fork.

[![CI](https://github.com/pcmnac/prilaku/actions/workflows/ci.yml/badge.svg)](https://github.com/pcmnac/prilaku/actions/workflows/ci.yml)

## Requirements

- Java 21 or newer (the build sets `maven.compiler.release` to 21).
- Maven is not needed: use the wrapper (`./mvnw`).

## Install

No version has been published to Maven Central or any other registry. The coordinates are:

```xml
<dependency>
  <groupId>com.github.pcmnac</groupId>
  <artifactId>prilaku</artifactId>
  <version>0.2.0</version>
</dependency>
```

Until a release exists, install it into your local Maven repository:

```sh
git clone https://github.com/pcmnac/prilaku.git
cd prilaku
./mvnw -B -ntp install
```

## Usage

```java
import static com.github.pcmnac.prilaku.Pku.$;

import com.github.pcmnac.prilaku.Pku;
import com.github.pcmnac.prilaku.annotation.Behavior;
import com.github.pcmnac.prilaku.annotation.BehaviorOf;
import com.github.pcmnac.prilaku.annotation.Domain;

// domain objects
public class Account {
  public String number;
  public double amount;
}

public class PremiumAccount extends Account {}

// a behavior is an interface annotated with @Behavior
@Behavior
public interface Serializer {
  String serialize();
}

// its implementation is bound to a domain class; the domain object is injected into the @Domain field
@BehaviorOf(Account.class)
public class JsonAccountSerializer implements Serializer {
  @Domain Account account;

  @Override
  public String serialize() {
    return "{ number: \"" + account.number + "\", amount: " + account.amount + " }";
  }
}

public class Main {
  public static void main(String[] args) {
    // finds every @BehaviorOf class under the package (uses org.reflections)
    Pku.registerAnnotated("com.example");

    Account account = new PremiumAccount();
    account.number = "123456";
    account.amount = 1000.65;

    // PremiumAccount has no Serializer of its own, so the one of its superclass Account is used
    System.out.println($(account).get(Serializer.class).serialize());
  }
}
```

How it works (see `Pku`):

- `Pku.registerAnnotated(package)` scans a package for `@BehaviorOf` classes and registers each one for every
  `@Behavior` interface it implements. `Pku.register(domainClass, behaviorInterface, implementation)` does the same by hand.
- `Pku.get(domainObject, behaviorInterface)` (or `$(domainObject).get(...)`) looks for an implementation registered for the
  domain object's class, then for its superclasses (up to, but not including, `Object`), so the most specific one wins.
- A new behavior instance is created on every call and the domain object is injected into its `@Domain` field(s).
- Instances are created by an `InstanceProvider`. If the classpath has a provider registered through
  `java.util.ServiceLoader` (`META-INF/services/com.github.pcmnac.prilaku.provider.InstanceProvider`), the first one is used;
  otherwise `DefaultInstanceProvider`, which calls the public no-argument constructor.
- Registration and instance creation are logged at `DEBUG` through `java.lang.System.Logger`.

### Companion: prilaku-cdi-provider

[`prilaku-cdi-provider`](https://github.com/pcmnac/prilaku-cdi-provider) is an `InstanceProvider` that obtains behavior
instances from CDI, so behaviors can use `@Inject`. It depends on this library, so **release `prilaku` first**, then update
the version in `prilaku-cdi-provider` if it changed.

## Build

```sh
./mvnw -B -ntp verify
```

`verify` runs the enforcer rules, compiles with `-Xlint:all`, runs the JUnit 5 tests, checks formatting (Spotless with
google-java-format) and runs SpotBugs. Format the sources with `./mvnw spotless:apply`.

## Project layout

- `BehaviorRegistry`: the registry and lookup; `BehaviorException`: its failure type.
- `Pku`: static facade over a default registry (`$` helper and the `Enhanced` wrapper).
- `annotation/`: `@Behavior`, `@BehaviorOf`, `@Domain`.
- `provider/`: the `InstanceProvider` extension point and `DefaultInstanceProvider`.

`Pku` is a convenience facade over one process-wide `BehaviorRegistry`. When you need isolation (tests, several contexts) create
your own: `new BehaviorRegistry(new DefaultInstanceProvider())`, then `register(...)`, `registerAll(Impl.class, ...)` (no classpath
scanning) or `registerAnnotated("com.example")`, and `get(domainObject, Behavior.class)`. A registry is thread-safe, and a missing
or failing behavior raises `BehaviorException`.

## Supply-chain protections

- Every dependency and plugin has an exact version (no ranges, `SNAPSHOT`, `LATEST` or `RELEASE`); `maven-enforcer-plugin`
  fails the build on dynamic versions, plugins without a version and dependency convergence problems.
- The Maven wrapper pins Maven 3.9.15 and checks the distribution (`distributionSha256Sum`) and the wrapper jar
  (`wrapperSha256Sum`).
- The jar is built reproducibly (`project.build.outputTimestamp`).
- CI pins every GitHub Action by commit SHA, runs with read-only permissions, and has CodeQL and dependency review on pull
  requests. Dependabot (Maven and GitHub Actions, weekly, 3-day cooldown) proposes the updates.
- Nothing is published or deployed by the workflows.

## Documentation

[AGENTS.md](AGENTS.md) (for coding agents), [docs/adr](docs/adr/README.md) (decisions), [CONTRIBUTING.md](CONTRIBUTING.md).

## Security

See [SECURITY.md](SECURITY.md).

## License

[Apache License 2.0](LICENSE).
