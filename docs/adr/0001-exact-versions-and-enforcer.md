# 0001: Exact versions, Maven enforcer and a checksummed wrapper

- Status: Accepted
- Date: 2026-12-09

## Context
The original build had no wrapper and a `0.0.1-SNAPSHOT` version. A dynamic or changed dependency would be picked up silently.

## Decision
- Every dependency and plugin has an exact version, set as properties in `pom.xml`; the JUnit BOM is imported in `dependencyManagement`.
- `maven-enforcer-plugin` requires Maven 3.9+ and Java 21+, bans dynamic versions, `SNAPSHOT`, `LATEST` and `RELEASE` plugins, requires
  plugin versions, and runs `dependencyConvergence`.
- The Maven wrapper pins Maven 3.9.15 with `distributionSha256Sum` and `wrapperSha256Sum`.
- The jar is reproducible (`project.build.outputTimestamp`).
- The version moved from `0.0.1-SNAPSHOT` to `0.1.0`, because the enforcer bans SNAPSHOTs and `perilaku-cdi-provider` depends on this artifact.

## Consequences
- Dependency and plugin updates are explicit diffs (Dependabot opens them weekly with a 3-day cooldown).
- Release order is fixed: `perilaku` first, then `perilaku-cdi-provider`.
