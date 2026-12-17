# Carrionwake

Carrionwake is a Fabric mod for Minecraft 1.20.1. When an animal dies it leaves a body instead of dropping its loot. Right-click the body within 30 seconds to collect the drops. Leave it too long and the loot is lost and a feral zombie rises in its place.

[![CI](https://github.com/cjber/carrionwake/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/carrionwake/actions/workflows/ci.yml)

Download it from [Modrinth](https://modrinth.com/mod/carrionwake) or [GitHub Releases](https://github.com/cjber/carrionwake/releases).

![A Feral Cow leads more risen animals over a hilltop at sunset. The cow corpse in front has not risen yet and smokes as its time runs out.](docs/screenshots/feral-zombie.png)

## Playing

Any animal leaves a body where it dies: cows, sheep, pigs, chickens, horses and modded animals alike. Skeleton horses and zombie horses are already dead, so they drop their loot as normal. Right-click the body with an empty hand or any item to collect the loot it would have dropped. Saddles, horse armour, carried items and experience still drop at the moment of death.

![Harvesting three sheep corpses in time drops their wool and mutton and earns the Still Fresh advancement.](docs/screenshots/harvest-loot.png)

Look at a body from within five blocks and the action bar shows how many seconds are left. Smoke also starts to rise from it in the last ten seconds.

![Aiming at a pig corpse shows the seconds left before it rises.](docs/screenshots/countdown-hint.png)

If the window runs out, a feral zombie rises where the body lay. It keeps the body of the animal it came from, and a vanilla animal comes back rotting, with greyed hide, bare ribs, torn skin and glowing eyes. It is named after that animal, so a cow becomes a Feral Cow. It is faster than an ordinary zombie and larger animals make tougher ones. On Peaceful the body decays and nothing rises.

Fire is the other way to deal with a body. A burning body smoulders for about a second and never rises, and its loot is cooked as it is released, so raw beef becomes steak. Lava destroys the body and its loot.

![One pig corpse is on fire. The other has already burned and left a cooked porkchop.](docs/screenshots/burning-corpse.png)

Baby animals leave empty bodies that rise as small, quick ferals. Tamed pets leave no body and drop their loot normally. Bodies keep the animal's appearance, fall with gravity and float in water, and time keeps passing while you are away, so an overdue body rises as soon as its chunk loads again.

![A horse corpse floats on a pond.](docs/screenshots/floating-corpse.png)

Three advancements track the loop: Carrionwake for handling a body, Still Fresh for harvesting one in time and Wake the Dead for letting one rise.

## Other mods and data packs

Two entity type tags control which mobs leave bodies, so no code is needed:

- `carrionwake:no_corpse`: mobs that drop their loot as normal. This wins over everything else.
- `carrionwake:leaves_corpse`: mobs that are not animals but should leave a body, for example `minecraft:iron_golem` or a modded creature.

Add entries from a data pack at `data/carrionwake/tags/entity_types/`. Players are never affected.

## Config

The server writes `config/carrionwake.json` on first launch. The mod works without editing it. Restart after changes. Clients do not need the file.

- `harvestSeconds`: seconds before a body rises. Default 30, clamped to 1 to 600.
- `feralZombieSpeed`: movement speed of a feral zombie. Default 0.32, clamped to 0.1 to 0.6.
- `babyAnimalsLeaveCorpses`: whether baby animals leave an empty body. Default true.
- `tamedAnimalsLeaveCorpses`: whether tamed wolves, cats, parrots and horses leave a body. Default false.
- `fireCooksCorpses`: whether fire and lava deal with a body as described above. Default true.
- `showCountdown`: whether the action bar shows the seconds left. Default true.

![With tamedAnimalsLeaveCorpses turned on, a tamed wolf leaves a corpse that keeps its collar.](docs/screenshots/config-in-use.png)

## Install

Put Fabric API for 1.20.1 and the Carrionwake jar in the `mods` folder of both the client and the server, with Fabric Loader 0.20.1 or newer. Singleplayer needs only the client folder.

## Development

Use JDK 25 or newer to run Gradle. The mod compiles for Java 17.

```sh
./gradlew build runGametest
./scripts/capture.sh
```

`build` runs checkstyle, the JUnit tests and packages the jar. `runGametest` starts a headless server and runs the Fabric game tests. `scripts/capture.sh` rebuilds `docs/screenshots/` in and around a plains village of a fixed seed on Xvfb, using the test-only source set in `src/capture/`. See [AGENTS.md](AGENTS.md) for conventions.

## Licence

MIT. See [LICENSE](LICENSE).

[Contribute](CONTRIBUTING.md) · [Report a security issue](https://github.com/cjber/carrionwake/security/policy)
