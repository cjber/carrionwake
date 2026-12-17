# Development

Use JDK 25 or newer to run Gradle. The mod compiles for Java 17 and targets Minecraft 1.20.1.

```sh
./gradlew checkstyleMain checkstyleClient checkstyleGametest checkstyleCapture
./gradlew build runGametest
./gradlew runClient
./scripts/capture.sh
```

`build` compiles, checks style, runs the JUnit tests and packages the jar. `runGametest` starts a headless server and runs the Fabric game tests. `scripts/capture.sh` rebuilds the screenshots from a fresh flat world on Xvfb using the test-only `capture` source set under `src/capture`, which is not packaged in the jar. A signed `vX.Y.Z` tag on `main` triggers the release workflow.

## Conventions

- Pure rules and config parsing live in `CarrionRules` and `ConfigLoader`, free of Minecraft types, with unit tests under `src/test`.
- World behaviour and every README promise get a Fabric gametest under `src/gametest`.
- Tunables live in `CarrionConfig` and `config/carrionwake.json`; the mod works with no file present.
- Client rendering lives in `src/client`; corpse state is synced through the tracked `LOOK` tag.
- Advancements use `minecraft:impossible` triggers granted explicitly by `CorpseEntity`, because 1.20.1 has no public API to register custom criteria.
- `CorpseDeathMixin` names why it exists: Fabric API has no event for diverting death loot.
- Every player-facing change adds a bullet under `## [Unreleased]` in `CHANGELOG.md`.

## Release

Set `version` in `gradle.properties`, move the `## [Unreleased]` notes under a dated `## [x.y.z]` heading, merge, then push a signed tag: `git tag -s vx.y.z -m vx.y.z && git push origin vx.y.z`. `release.yml` checks the tag, version and changelog, builds the jar, creates the GitHub release with the jar attached, and publishes to CurseForge once `CURSEFORGE_TOKEN` is set.

## Standards

- `repo-standards`: the RS-* requirements every cjber repo meets.
- `game-mod`: the MOD-* requirements every cjber game mod meets.
- `minecraft-mod`: build, test, capture and release conventions for Fabric mods.
