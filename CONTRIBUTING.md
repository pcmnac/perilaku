# Contributing

## Setup
JDK 21 or newer. Use the Maven wrapper (`./mvnw`); Maven itself is not needed.

```sh
./mvnw -B -ntp verify    # enforcer, tests, Spotless check, SpotBugs: what CI runs
./mvnw spotless:apply    # fix formatting
```

## Flow
1. Branch from an up-to-date `main`.
2. Make the change, with a test when it changes behavior. Run `./mvnw -B -ntp verify`.
3. Open a pull request to `main`. CI runs `verify`, CodeQL and dependency review. Do not push to `main` directly.

## Commits
Short imperative subject. Dependabot uses the `⬆️` prefix for dependency bumps.

## Dependencies
- Exact versions only, in the `pom.xml` properties; the enforcer rejects ranges, `SNAPSHOT`, `LATEST` and `RELEASE`.
- GitHub Actions are pinned by commit SHA with a version comment.
- `prilaku-cdi-provider` depends on this artifact: release `prilaku` first.

## Security
Report vulnerabilities privately as described in [SECURITY.md](./SECURITY.md), not in public issues.

See also [AGENTS.md](./AGENTS.md) and the decisions in [docs/adr](./docs/adr/README.md).
