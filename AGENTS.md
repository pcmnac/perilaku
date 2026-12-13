# AGENTS.md

Perilaku: "an attempt to use real OO in layered Java projects". Domain objects get behaviors: an interface annotated `@Behavior`, an
implementation annotated `@BehaviorOf(DomainClass)`, and `$(domainObject).get(Behavior.class)` returns an instance bound to the object.
Java 17+ library, Maven, MIT. Published on Maven Central (`io.github.pcmnac:perilaku`), released by tag (see CONTRIBUTING.md). Companion: `pcmnac/perilaku-cdi-provider` (depends on this one).

## Layout
- `src/main/java/io/github/pcmnac/perilaku/BehaviorRegistry.java` thread-safe registry and lookup (one per context); `Perilaku.java` static facade over a default registry (`$` helper, `Enhanced` wrapper); `BehaviorException`.
- `BehaviorModule` (ServiceLoader registration), `ClasspathScanner` (the only user of the optional `org.reflections`).
- `annotation/` `@Behavior`, `@BehaviorOf`, `@Domain`. `provider/` `InstanceProvider` (extension point, found via `ServiceLoader`) and `DefaultInstanceProvider`.
- `src/test/java/` JUnit 5 + AssertJ tests. `.mvn/wrapper/` Maven wrapper with checksums.
- `.github/workflows/` CI (`ci.yml`) and CodeQL (`codeql.yml`). `docs/adr/` decisions.

- `src/test/java/.../examples/ExamplesTest.java` holds the code quoted in `README.md` and `docs/`; change a snippet there, then update the docs.
- `docs/` user documentation (Mermaid diagrams, `docs/images/*.svg`), `docs/guides/`, `docs/adr/`.

## Commands
- `./mvnw -B -ntp verify` enforcer rules, compile with `-Xlint:all`, tests, JaCoCo coverage gate, jar, Spotless check, SpotBugs (what CI runs)
- `./mvnw spotless:apply` format sources (google-java-format)
- `./mvnw -B -ntp install` install into the local Maven repository
- Needs JDK 17 or newer (CI runs 17 and 21); use the wrapper, not a system Maven.

## Conventions
- Every dependency and plugin has an exact version (properties in `pom.xml`). No ranges, `SNAPSHOT`, `LATEST` or `RELEASE`;
  `maven-enforcer-plugin` fails the build on them, and on dependency convergence problems.
- The Maven wrapper is pinned with `distributionSha256Sum` and `wrapperSha256Sum`; update them with the wrapper version.
- Keep the public API (`Perilaku`, `Perilaku.Enhanced`, `BehaviorRegistry`, annotations, `InstanceProvider`) stable; logging goes through `System.Logger`.
- GitHub Actions are pinned by full commit SHA with a `# vX.Y.Z` comment. Dependabot commits start with the `⬆️` prefix.

## Docs
- `integration-tests/jpa` is a separate Maven project (Hibernate + H2), built by the `jpa` CI job after installing the library.
- `benchmarks/` is a separate Maven project (JMH); run `benchmarks/run.sh`. It is not part of the build or CI.
- Add user-visible changes to `CHANGELOG.md`.
- `examples/shop` is a separate Maven project (built by the `examples` CI job after installing the library).
- Docs quote `ExamplesTest` regions marked `// [start:name]` / `// [end:name]`; keep them compiling and in sync.
- No runtime dependencies in the core; `org.reflections` stays optional.

## Documentation site
- `mkdocs.yml` + `docs/` build a Zensical site (it reads the Material-style mkdocs.yml; Material for MkDocs reaches end of life 2027-05-05) (`.github/workflows/docs.yml`, published to GitHub Pages from `main`).
- Python deps are hash-pinned in `requirements-docs.txt` (regenerate with `pip-compile --generate-hashes` from `requirements-docs.in`).
- Mermaid is fetched by `scripts/fetch-mermaid.sh` (pinned version, integrity-checked) so the site loads no CDN scripts. Local preview:
  `python -m venv .venv && .venv/bin/pip install --require-hashes -r requirements-docs.txt && ./scripts/fetch-mermaid.sh && .venv/bin/zensical serve`.
- After `zensical build`, `python3 scripts/build-ai-files.py` writes `llms.txt`, `llms-full.txt`, `.md` copies and JSON-LD into `_site` (it fails if a nav page is missing). `skills/perilaku/SKILL.md` and the root `llms.txt` are hand-written: update them when the API or the rules change.
- Node labels in Mermaid flowcharts go in double quotes (an unquoted `@` breaks the parser).

## Do not
- Loosen pins, skip the enforcer, Spotless or SpotBugs, or commit secrets or personal data.
- Publish, tag or release from the workflows, or add deploy jobs.
- Release or change the version without releasing `perilaku` before `perilaku-cdi-provider`.

## Commit messages and PR titles

Squash merges use the PR title. Style of the dsplay repositories: `<gitmoji> <type>(<scope>): <short imperative message>`, lowercase after
the colon, no trailing period; the scope is optional. Keep the `Co-Authored-By` line when an agent wrote the commit. Dependabot keeps `⬆️`.

| Gitmoji | Type            | Use for                                                            |
| ------- | --------------- | ------------------------------------------------------------------ |
| ✨      | `feat`          | new capability (`feat!` and a `BREAKING CHANGE:` line for a major) |
| 🐛      | `fix`           | bug fix                                                            |
| 📝      | `docs`          | documentation, ADRs, examples text                                 |
| ✅      | `test`          | tests only                                                         |
| ♻️      | `refactor`      | no behavior change                                                 |
| 👷      | `ci`            | workflows                                                          |
| ⬆️      | `chore(deps)`   | dependency updates                                                 |
| 🔧      | `chore`         | config, tooling, housekeeping                                      |
| 🔖      | `chore`         | release preparation                                                |
| 🔥      | `chore`         | removing code or files                                             |
| 🔒      | `fix(security)` | security fixes                                                     |
