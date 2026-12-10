# 0009: Relicense to MIT

- Status: Accepted
- Date: 2026-12-10

## Context
perilaku was under the Apache License 2.0, its companion `perilaku-cdi-provider` under MIT. One license across the family is simpler
for users. All commits come from the same author (the repository owner), so no one else's consent is needed.

## Decision
Use the MIT License for `perilaku`, `perilaku-cdi-provider` and `perilaku-spring-boot-starter`. `LICENSE`, the POM license element,
the README badge and the docs say MIT.

## Consequences
- Earlier commits were published under Apache 2.0; since the owner holds the copyright, the current license is MIT from this change on.
- No dependency or NOTICE obligations change: the library has no runtime dependencies.
