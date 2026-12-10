# 0007: Rename prilaku to perilaku

- Status: Accepted
- Date: 2026-12-10

## Context
The project was named *prilaku* in 2016 after looking up "behavior" in Google Translate. The correct Indonesian and Malay word is
*perilaku*; the old name was most likely a translation slip. The artifact was never published, so there are no consumers to migrate.

## Decision
Rename everything: the repository (`pcmnac/perilaku`), the Maven artifact (`com.github.pcmnac:perilaku`), the package
(`com.github.pcmnac.perilaku`), the `ServiceLoader` service names, and the static facade `Pku` to `Perilaku`. The companion is now
`perilaku-cdi-provider`. Earlier ADRs keep their text with the new name applied; they describe decisions, not history of names.

## Consequences
- Source and binary incompatible with the unpublished 0.2.0 development builds; there were no releases.
- Old links to the GitHub repository keep working through GitHub's redirect until a new repository takes the old name.
- The commit history before this change still says prilaku.
