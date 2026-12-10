# 0006: Zero-dependency core, richer lookup, and tested documentation

- Status: Accepted
- Date: 2026-12-10

## Context
To be useful to others the library had to be easy to adopt: no transitive dependencies, registration that does not scan the
classpath, behaviors that work for interfaces and records, and documentation that stays true. `org.reflections` was a hard
dependency used for two things: scanning and walking type hierarchies.

## Decision
- Walk class and interface hierarchies and collect `@Domain` fields with plain Java; make `org.reflections` an optional
  dependency used only by `registerAnnotated`, isolated in `ClasspathScanner`.
- Resolve behaviors by class chain first, then interfaces; so records and interface-keyed registrations work.
- Add `find` and `supports` (no exceptions), `BehaviorModule` (`ServiceLoader` registration), and constructor injection in
  `DefaultInstanceProvider` through a new `InstanceProvider.get(type, domainObject)` default method (existing providers keep working).
- Documentation code comes from `ExamplesTest`, which is compiled and run by the build; diagrams are Mermaid and SVG in the repository.

## Consequences
- The jar has no runtime dependencies; users who call `registerAnnotated` must add reflections themselves, and get a clear error if not.
- Interface lookup is breadth-first from the object's class; registering for the class remains the way to be explicit.
- Docs can drift from the code only in prose, not in snippets.
