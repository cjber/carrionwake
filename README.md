# Carrionwake

Carrionwake is a Fabric mod for Minecraft 1.20.1. Harvest fallen animals before their corpses rise as feral zombies.

[![CI](https://github.com/cjber/carrionwake/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/carrionwake/actions/workflows/ci.yml)

| Fresh corpse | After 30 seconds |
| --- | --- |
| ![A fallen cow on its side in a grassy clearing.](docs/screenshots/fallen-cow.png) | ![The feral zombie standing where the cow fell.](docs/screenshots/feral-zombie.png) |

## Play

Install Fabric Loader 0.20.1 or newer for Minecraft Java Edition 1.20.1. Put Fabric API for 1.20.1 and the Carrionwake jar in the client and server `mods` folders. To build the jar from source, run `./gradlew build` with JDK 25 or newer and use `build/libs/carrionwake-1.0.0.jar`.

Kill a cow and right-click its fallen body within 30 seconds to release its beef and any leather. Leave a second corpse alone on Easy, Normal or Hard and a fast zombie will rise in its place. On Peaceful the corpse decays.

[Contribute](CONTRIBUTING.md) · [Report a security issue](https://github.com/cjber/carrionwake/security/policy)
