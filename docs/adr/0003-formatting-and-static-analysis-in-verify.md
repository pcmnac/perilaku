# 0003: Spotless and SpotBugs run in verify

- Status: Accepted
- Date: 2026-12-09

## Context
The repo had no formatter, no static analysis and a test without assertions.

## Decision
`./mvnw verify` runs the enforcer, compiles with `-Xlint:all`, runs JUnit 5 + AssertJ tests, then a Spotless check (google-java-format 2.0.0)
and SpotBugs (effort Max, threshold Medium). `./mvnw spotless:apply` fixes formatting.

## Consequences
- One command is the whole gate, locally and in CI.
- Unformatted code or a SpotBugs finding of Medium or higher fails the build.
