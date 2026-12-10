# 0004: CI, CodeQL, dependency review and SHA-pinned actions

- Status: Accepted
- Date: 2026-12-09

## Context
The repo had no CI. Supply-chain risk also exists in workflow actions, not only in libraries.

## Decision
- `ci.yml` runs on push to `main` and on pull requests with `contents: read`: Temurin 21 with `cache: maven`, then `./mvnw -B -ntp verify`.
- `codeql.yml` runs CodeQL (Java) on push to `main`, pull requests and weekly; a `dependency-review` job runs on pull requests.
- Every `uses:` is pinned by full commit SHA with a `# vX.Y.Z` comment; Dependabot (Maven and GitHub Actions) bumps both.
- The workflows publish and deploy nothing.

## Consequences
- Pull requests fail on the `verify` gate or risky new dependencies.
- Action updates arrive through Dependabot PRs instead of moving tags.
