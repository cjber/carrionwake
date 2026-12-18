# Development

Use JDK 25 or newer to run Gradle. Stonecutter builds one source tree for Minecraft 1.20.1 (Java 17), 1.21.1 (Java 21), 1.21.11 (Java 21) and 26.4.1 (Java 25). Architectury Loom branches hold the loader code: `fabric` and `forge` for 1.20.1, and `fabric` and `neoforge` for 1.21.1, 1.21.11 and 26.4.1. No cell is dropped: every cell compiles and packages.

Shared code lives in `src/main`; loader adapters sit behind `CarrionPlatform` and `CarrionClientPlatform` in `fabric/src`, `forge/src` and `neoforge/src`. Per-version values live in `versions/<version>/gradle.properties`. `build.gradle.kts` is the shared common build script; `*.26.gradle.kts` selects the unobfuscated Loom plugin for 26.4.1.

```sh
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.20.1:test :fabric:1.20.1:build
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.20.1:test :forge:1.20.1:build
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.21.1:test :fabric:1.21.1:build
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.21.1:test :neoforge:1.21.1:build
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.21.11:test :fabric:1.21.11:build
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.21.11:test :neoforge:1.21.11:build
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :26.4.1:test :fabric:26.4.1:build
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :26.4.1:test :neoforge:26.4.1:build
./scripts/capture.sh
```

Run all cells by repeating the matching line for each cell, one at a time. `build` compiles and packages the cell's jar; `test` runs the shared JUnit tests. Build and test one cell at a time on this workstation, and run `./gradlew --stop` when done. `scripts/capture.sh` rebuilds the screenshots in and around a plains village of a fixed seed on Xvfb using the test-only `capture` source set under `fabric/src/capture` (1.21.1 Fabric cell), which is not packaged in the jar. Each shot is staged by the function of the same name in `fabric/src/capture/resources/data/carrionwake_capture/function`. A signed `vX.Y.Z` tag on `main` triggers the release workflow, which builds every cell and publishes each jar with its own Minecraft version and loader.

## Conventions

- Pure rules and config parsing live in `CarrionRules` and `ConfigLoader`, free of Minecraft types, with unit tests under `src/test`.
- World behaviour and every README promise get a gametest in `src/gametest`, wrapped per loader in `<loader>/src/gametest` and run with `:<loader>:<version>:runGameTest`. Every cell runs the same 33 tests; the report of 1.21.11 and 26.4.1 lists 34 because the game itself adds `minecraft:always_pass` there.
- Tunables live in `CarrionConfig` and `config/carrionwake.json`; the mod works with no file present.
- Client rendering lives in `src/main` (`CorpseRenderer`, `FeralRenderer`); corpse state is synced through the tracked `LOOK` tag.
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
