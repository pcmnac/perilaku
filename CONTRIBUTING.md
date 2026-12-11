# Contributing

## Setup
JDK 17 or newer (CI runs 17 and 21). Use the Maven wrapper (`./mvnw`); Maven itself is not needed.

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
- `perilaku-cdi-provider` depends on this artifact: release `perilaku` first.

## Security
Report vulnerabilities privately as described in [SECURITY.md](./SECURITY.md), not in public issues.

See also [AGENTS.md](./AGENTS.md) and the decisions in [docs/adr](./docs/adr/README.md).

## Documentation
User docs live in `docs/` and the README. Code samples come from `src/test/java/.../examples/ExamplesTest.java` (regions marked
`// [start:name]`); edit them there so the build keeps them honest, then update the docs that quote them.

## Releasing (maintainer)
1. Set the final version in `pom.xml` (no `-SNAPSHOT`), update `CHANGELOG.md`, merge to `main`.
2. Push a tag that equals the version: `git tag v0.2.0 && git push origin v0.2.0`.
3. The `release` workflow builds, signs and uploads the bundle to the Central Portal. It does not publish by itself.
4. Review the deployment at https://central.sonatype.com/publishing/deployments and press **Publish**. A published version cannot be removed.

Required secrets (environment `release`): `CENTRAL_USERNAME`, `CENTRAL_PASSWORD` (Central Portal user token), `GPG_PRIVATE_KEY`, `GPG_PASSPHRASE`.
