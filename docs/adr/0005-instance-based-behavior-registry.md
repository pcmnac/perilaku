# 0005: Instance-based, thread-safe behavior registry

- Status: Accepted
- Date: 2026-12-10

## Context
The registry lived in static fields of `Perilaku`: one process-wide map, no way to isolate tests or contexts. Registration was a
check-then-put on a `ConcurrentHashMap` (two threads could race on the first implementation of a behavior), the `@Domain` fields were
looked up by reflection on every `get`, errors were wrapped twice in a bare `RuntimeException`, and `registerAnnotated` was the only
way to register in bulk, which needs classpath scanning.

## Decision
Add `BehaviorRegistry`, an instance with the same operations (`register`, `registerAnnotated`, `get`) plus `registerAll(Class...)`
for explicit registration without scanning. It registers with `computeIfAbsent`, caches the `@Domain` fields per implementation,
checks that an implementation really implements its behavior, and fails with `BehaviorException`. `Perilaku` stays, as a static facade
over a default registry, so existing code keeps working. The version moves to 0.2.0 for the new API.

## Consequences
- Tests and independent contexts can use their own registry; the static facade is still process-wide.
- `registerAnnotated` still depends on `org.reflections`; `registerAll` avoids it.
- Callers that caught `RuntimeException` still work (`BehaviorException` extends it), but the exception no longer wraps its own message.
