# Architecture decision records

Short records of decisions that shape this repo. Format (MADR-lite): Title, Status, Context, Decision, Consequences.

| ADR | Title |
| --- | --- |
| [0001](./0001-exact-versions-and-enforcer.md) | Exact versions, Maven enforcer and a checksummed wrapper |
| [0002](./0002-java-21-baseline.md) | Java 21 baseline and reflections 0.10.2 (baseline superseded by 0008) |
| [0003](./0003-formatting-and-static-analysis-in-verify.md) | Spotless and SpotBugs run in verify |
| [0004](./0004-ci-and-security-scanning.md) | CI, CodeQL, dependency review and SHA-pinned actions |
| [0005](./0005-instance-based-behavior-registry.md) | Instance-based, thread-safe behavior registry |
| [0006](./0006-core-without-runtime-dependencies.md) | Zero-dependency core, richer lookup and tested documentation |
| [0007](./0007-rename-to-perilaku.md) | Rename prilaku to perilaku |
| [0008](./0008-maven-central-group-id-and-java-17.md) | io.github.pcmnac group id and a Java 17 baseline |
| [0009](./0009-relicense-to-mit.md) | Relicense to MIT |
| [0010](./0010-docs-site-on-zensical.md) | Build the docs site with Zensical |
| [0011](./0011-release-to-maven-central.md) | Release to Maven Central from a tag, with a manual publish step |

## Adding one
Copy the last file, use the next number and a short kebab-case name, set `Status` (`Proposed`, `Accepted`, `Superseded by NNNN`),
date it, and add a row above. Do not rewrite an accepted ADR; write a new one that supersedes it.
