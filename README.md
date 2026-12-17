# Carrionwake

Carrionwake is a Fabric mod for Minecraft 1.20.1. Kill an animal and right-click its body within 30 seconds to collect the loot before it rises as a feral zombie.

[![CI](https://github.com/cjber/carrionwake/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/carrionwake/actions/workflows/ci.yml)

![A harvested sheep drops mutton and white wool on the grass.](docs/screenshots/harvest-loot.png)

## Play

A fallen cow, sheep, pig, chicken or other animal leaves a body where it died. Right-click the body with an empty hand or any item to collect the loot it would normally have dropped. Saddles, horse armour, carried items and experience still drop on death as usual.

You have 30 seconds of game time to harvest the body. After that the remaining loot is lost and a feral zombie rises in its place. The zombie moves faster than an ordinary zombie, and animals that were larger in life leave tougher feral zombies. On Peaceful difficulty the body decays and no zombie rises.

![A feral zombie standing where the cow corpse rose.](docs/screenshots/feral-zombie.png)

Baby animals leave empty bodies that can still rise. Tamed pets leave no body and drop their loot normally. Time keeps passing while you are away, so an overdue body rises as soon as its chunk ticks again.

Corpses keep the animal's appearance, fall with gravity and float in water. Smoke rises from a body near the end of its window. Harvesting plays a pickup sound and letting one rise plays a zombie call.

![A cow corpse floats on the surface of a pond.](docs/screenshots/floating-corpse.png)

## Advancements

- **Carrionwake**: handle a fallen animal.
- **Still Fresh**: harvest a corpse before its window ends.
- **Wake the Dead**: leave a corpse to rise as a feral zombie.

![Harvesting a cow shows the Still Fresh advancement toast.](docs/screenshots/advancement-toast.png)

## Configure

On first launch the mod writes `config/carrionwake.json` on the server. It works without editing the file. Restart the game or server after changing it. The settings apply on the server, so clients do not need the file.

| Field | Default | Meaning |
| --- | --- | --- |
| `harvestSeconds` | `30` | Time in seconds before a corpse rises. Values less than 1 or more than 600 are clamped. |
| `feralZombieSpeed` | `0.32` | Movement speed of a risen feral zombie. Values less than 0.1 or more than 0.6 are clamped. |
| `babyAnimalsLeaveCorpses` | `true` | Whether baby animals leave an empty corpse. |
| `tamedAnimalsLeaveCorpses` | `false` | Whether tamed wolves, cats, parrots and horses leave a corpse. |

![A tamed wolf leaves a corpse on the grass with tamedAnimalsLeaveCorpses enabled in config/carrionwake.json.](docs/screenshots/config-in-use.png)

## Install

Install Fabric Loader 0.20.1 or newer for Minecraft Java Edition 1.20.1. Put Fabric API for 1.20.1 and the Carrionwake jar in the `mods` folders of both the client and the server. Carrionwake works in multiplayer when both sides have the mod installed.

## Compatibility

- Minecraft Java Edition 1.20.1
- Fabric Loader 0.20.1 or newer
- Fabric API
- Client and dedicated server

## Development

Use JDK 25 or newer to run Gradle. The mod compiles for Java 17 and targets Minecraft 1.20.1.

```sh
./gradlew checkstyleMain checkstyleClient checkstyleGametest checkstyleCapture
./gradlew build runGametest
./gradlew runClient
./scripts/capture.sh
```

`./gradlew build` runs the JUnit tests and builds the jar in `build/libs/`. `runGametest` starts a headless server and runs the Fabric game tests. `./scripts/capture.sh` rebuilds the screenshots in `docs/screenshots/` from a fresh flat world on Xvfb using the test-only capture source set in `src/capture/`. Rules and config parsing live in `dev.carrionwake.CarrionRules` and `dev.carrionwake.ConfigLoader` with unit tests under `src/test`; world behaviour is covered by gametests under `src/gametest`.

## Licence

MIT. See [LICENSE](LICENSE).

[Contribute](CONTRIBUTING.md) · [Report a security issue](https://github.com/cjber/carrionwake/security/policy)
