# Changelog

All notable changes. The format follows [Keep a Changelog](https://keepachangelog.com/); versions follow
[Semantic Versioning](https://semver.org/). 1.0.0 is the first stable release; 0.2.0 was the first on Maven Central.

## [Unreleased]

### Added
- JaCoCo coverage gate in `verify` (line 90%, branch 85%), so coverage cannot drop unnoticed.

## [1.0.0] - 2026-12-12

First stable release. The public API (`Perilaku`, `BehaviorRegistry`, `@Domain`, `@BehaviorOf`, `BehaviorModule`, `InstanceProvider`) is now covered by Semantic Versioning.

### Changed
- License: MIT (was Apache 2.0), aligned with the companion projects. Added a Code of Conduct.

### Added
- AI assistant support: an agent skill (`skills/perilaku/SKILL.md`), `llms.txt` (also generated for the site with `llms-full.txt`, Markdown copies of the pages and JSON-LD), a docs page "Use with AI assistants" and Copilot instructions.
- Spring Boot guide (the starter lives in `perilaku-spring-boot-starter`).
- Integration test against Hibernate 7 entities and proxies (`integration-tests/jpa`) and a JPA guide, including the base-typed proxy caveat.

## [0.2.0] - development

### Added
- `BehaviorRegistry`: instance-based, thread-safe registry; `Perilaku` (the former `Pku`) is now a facade over a default one.
- Behaviors registered for interfaces apply to every implementer, records included.
- Constructor injection of the domain object; `find`, `supports`, `registerAll`, `BehaviorModule` (`ServiceLoader` registration).
- `BehaviorException` for missing behaviors and instantiation failures.
- Documentation site (Zensical, reading mkdocs.yml), architecture diagrams, tested examples, JMH benchmarks in `benchmarks/`.

### Changed
- Renamed from *prilaku* to *perilaku*; group id and package `io.github.pcmnac`; Java 17 baseline.
- `org.reflections` is optional and only used by `registerAnnotated`; the core has no runtime dependencies.

### Fixed
- Race on the first registration of a behavior; `@Domain` field lookup is cached; constructor lookup is cached.
