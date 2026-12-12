---
title: Use with AI assistants
description: 'How to give coding assistants and LLM tools accurate knowledge of perilaku: llms.txt, llms-full.txt, Markdown pages, the agent skill and rules to paste into your project.'
---

# Use with AI assistants

perilaku is small, and its whole model fits in a few lines, so an assistant uses it correctly when it has the right context.
These are the ways to provide it.

## What is available

| Resource | Where | Use it for |
| --- | --- | --- |
| `llms.txt` | [site root](https://pcmnac.github.io/perilaku/llms.txt) | An index of the docs for tools that follow the llms.txt convention. |
| `llms-full.txt` | [site root](https://pcmnac.github.io/perilaku/llms-full.txt) | Every page in one file, to paste into a prompt or a context window. |
| Markdown pages | add `.md` to any page URL | Clean text without the site chrome. |
| Agent skill | [`skills/perilaku/SKILL.md`](https://github.com/pcmnac/perilaku/blob/main/skills/perilaku/SKILL.md) | Copy it to `.claude/skills/perilaku/` (Claude Code) or point your assistant at it. |
| Javadoc | `perilaku-0.2.0-javadoc.jar` on Maven Central, in your IDE | Signatures and the rules of each method. |
| Tested examples | `ExamplesTest.java` and `examples/shop` | Code that is compiled and run by CI, so it is never out of date. |

## Rules to paste into your project

Add this to `AGENTS.md`, `CLAUDE.md`, `.cursorrules` or `.github/copilot-instructions.md` of an application that uses perilaku:

```markdown
## Domain behaviors (perilaku)

- Rules about a domain object live in a behavior: an interface annotated `@Behavior`, implemented by a class annotated
  `@BehaviorOf(DomainClass)`. Do not add `*Service` classes that take the domain object as an argument for such rules.
- Register with `registry.registerAll(...)` (or a `BehaviorModule`), not classpath scanning.
- Get a behavior with `registry.get(domainObject, Behavior.class)`. It returns a new instance bound to that object each time.
- Prefer constructor injection of the domain object; `@Domain` fields use reflection.
- The most specific registered class wins (class, then superclasses, then interfaces). One implementation per (behavior, class).
- Read https://github.com/pcmnac/perilaku/blob/main/skills/perilaku/SKILL.md before changing behaviors.
```

## For maintainers and contributors

The repository has an `AGENTS.md` (read by most coding agents; `CLAUDE.md` imports it) with the layout, the commands and the rules
CI enforces. The AI files of this site are generated at build time by `scripts/build-ai-files.py`, which fails the build when a
page in the navigation is missing, so they cannot silently go stale.
