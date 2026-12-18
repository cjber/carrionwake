# Development

Use JDK 25 or newer to run Gradle. The mod compiles for Java 17 and targets Minecraft 1.20.1.

```sh
./gradlew checkstyleMain checkstyleClient checkstyleGametest checkstyleCapture
./gradlew build runGametest
./gradlew runClient
./scripts/capture.sh
```

`build` compiles, checks style, runs the JUnit tests and packages the jar. `runGametest` starts a headless server and runs the Fabric game tests. `scripts/capture.sh` rebuilds the screenshots in and around a plains village of a fixed seed on Xvfb using the test-only `capture` source set under `src/capture`, which is not packaged in the jar. Each shot is staged by the function of the same name in `src/capture/resources/data/carrionwake_capture/functions`. A signed `vX.Y.Z` tag on `main` triggers the release workflow.

## Conventions

- Pure rules and config parsing live in `CarrionRules` and `ConfigLoader`, free of Minecraft types, with unit tests under `src/test`.
- World behaviour and every README promise get a Fabric gametest under `src/gametest`.
- Tunables live in `CarrionConfig` and `config/carrionwake.json`; the mod works with no file present.
- Client rendering lives in `src/client`; corpse state is synced through the tracked `LOOK` tag.
- Advancements use `minecraft:impossible` triggers granted explicitly by `CorpseEntity`, because 1.20.1 has no public API to register custom criteria.
- Which mobs leave corpses is data: animals by default, `carrionwake:no_corpse` removes a type and `carrionwake:leaves_corpse` adds a non-animal type (1.20.1 tag directory is `tags/entity_types`).
- Which feral body an animal rises with is data too: the `carrionwake:rises_as/<family>` tags map species to a `FeralFamily`; a species in none rises as a hound. On the client each species has a `FeralSkin`: its family's model in `FeralModels` with its own extra parts, and its own texture and eyes layer under `textures/entity/feral/<species>.png`. A species without a skin wears its family's first. `FeralSkinTexturesTest` checks every tagged species has both textures.
- Fire (`fireCooksCorpses`) and the aimed-at countdown (`showCountdown`) are server-side only; the countdown is an action bar message from `CorpseEntity`, so the client has no extra code.
- `CorpseDeathMixin` names why it exists: Fabric API has no event for diverting death loot.
- Every player-facing change adds a bullet under `## [Unreleased]` in `CHANGELOG.md`.

## Release

Set `version` in `gradle.properties`, move the `## [Unreleased]` notes under a dated `## [x.y.z]` heading, merge, then push a signed tag: `git tag -s vx.y.z -m vx.y.z && git push origin vx.y.z`. `release.yml` checks the tag, version and changelog, builds the jar, creates the GitHub release with the jar attached, and publishes to CurseForge once `CURSEFORGE_TOKEN` is set.

## Standards

- `repo-standards`: the RS-* requirements every cjber repo meets.
- `game-mod`: the MOD-* requirements every cjber game mod meets.
- `minecraft-mod`: build, test, capture and release conventions for Fabric mods.
