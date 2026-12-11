# 0010: Build the docs site with Zensical

- Status: Accepted
- Date: 2026-12-11

## Context
The site used MkDocs 1.6 with Material for MkDocs, which goes into maintenance mode and reaches end of life on 2027-05-05. Its
authors' successor is Zensical, which reads the same `mkdocs.yml` and the same Markdown extensions.

## Decision
Build with `zensical build --clean` (version pinned and hash-pinned in `requirements-docs.txt`). `mkdocs.yml` stays as the
configuration file, with `site_dir: _site`. The vendored, integrity-checked Mermaid script is unchanged.

## Consequences
- No content change; all pages and diagrams render as before.
- `strict: true` is no longer enforced by the build tool; broken links are not caught automatically. Review pages in the PR preview.
- If Zensical drops `mkdocs.yml` support, move to `zensical.toml`.
