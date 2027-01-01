# Carrionwake

[![CI](https://github.com/cjber/carrionwake/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/carrionwake/actions/workflows/ci.yml) [![Release](https://img.shields.io/github/v/release/cjber/carrionwake)](https://github.com/cjber/carrionwake/releases/latest)

Carrionwake is a mod for Minecraft Java in which a dead animal leaves a body instead of its loot. Right-click the body within 30 seconds to collect the drops, or it rises as a feral: an undead version of the animal that hunts the rest of the herd.

![A Feral Mooshroom and a Feral Horse over a sheep corpse between two torches at the edge of a village at sunset](docs/screenshots/feral-outbreak.png)

A Feral Mooshroom and a Feral Horse stand over a sheep they killed at the edge of the village. Left alone, it rises too.

## Install

Download the Carrionwake jar for your Minecraft version and loader from [GitHub Releases](https://github.com/cjber/carrionwake/releases), and put it in the `mods` folder of both the client and the server. Singleplayer needs only the client folder. On Fabric, also install Fabric API for your Minecraft version and Fabric Loader 0.20.1 or newer. The Forge and NeoForge jars need only the loader.

## Harvest the body before it rises

Any animal leaves a body where it dies, including modded ones. Right-click it with an empty hand or any item but Grave Salt to collect the loot it would have dropped. Saddles, horse armour, carried items and experience still drop at death. Look at a body from within five blocks and the action bar shows the seconds left, and smoke rises from it in the last ten.

![A pig corpse under the crosshair with smoke rising from it and the seconds before it rises shown above the hotbar](docs/screenshots/countdown-hint.png)

Aiming at a pig corpse shows the seconds left before it rises, and smoke rises from it in the last ten.

![Mutton and wool on the grass in front of a sheep corpse, with a Still Fresh advancement message](docs/screenshots/harvest-loot.png)

Harvesting three sheep corpses in time drops their wool and mutton and earns the Still Fresh advancement.

## Every animal rises as its own kind

A body left too long loses its loot and rises as a feral, named after its animal, so a cow becomes a Feral Cow. Ferals come in seven bodies (cattle, swine, sheep and goats, fowl, mounts, hounds and bears), and every species keeps its own look: a fox stays orange with black socks, a panda keeps its patches, a goat its horns and beard, and mushrooms rot on a mooshroom's back. They are faster than zombies, larger animals make tougher ones, and babies rise as small, quick ferals. On Peaceful the body decays and nothing rises.

![A Feral Cow with a baby feral cow beside it, Mooshroom, Pig, Sheep, Goat and Chicken closing on a fenced pen at sunset, past a cow they killed](docs/screenshots/ferals-farm.png)

A pack of farm ferals, including a small baby feral cow, closes on a pen. Each keeps its animal's look: the mooshroom's rotting mushrooms, the goat's horns, the chicken's comb.

![A Feral Horse, Donkey, Mule, Llama, Trader Llama and Camel trampling a wheat field past a downed horse](docs/screenshots/ferals-mounts.png)

Mounts rise on one long necked body with a bare skull, each in its own coat, and trample the wheat past a downed horse.

![A Feral Wolf, Fox, Cat, Ocelot, Rabbit, Polar Bear and Panda around a dead fox in a snowy spruce wood at dusk](docs/screenshots/ferals-wild.png)

Wolves, foxes, cats and rabbits rise as lean hounds, polar bears and pandas as bulky bears, and each keeps its coat.

![A Feral Cow and more ferals running over a hilltop at sunset, past a cow corpse on its back](docs/screenshots/feral-zombie.png)

A Feral Cow and other ferals run over a hilltop at sunset, past a cow corpse that has not risen yet.

## Ferals hunt the herd

A feral goes after other animals as well as players. An animal it kills leaves a blighted body that gives off sculk souls and rises after 10 seconds instead of 30, so one feral left alone in a pasture turns the herd. Tamed pets are left alone.

![A Feral Wolf beside the sheep it killed, with sculk souls over the corpse and the seconds before it rises](docs/screenshots/blighted-corpse.png)

A Feral Wolf's kill gives off sculk souls and has only seconds left before it rises.

## Salt, marrow and broth

Ferals drop Carrion Marrow. Craft it with bone meal into two Grave Salt, and use the salt on a body to lay it to rest: it never rises and keeps its loot until you collect it. Marrow with a brown mushroom and a bowl makes Bone Broth, which fills six hunger and gives ten seconds of Regeneration.

![A cow corpse under the crosshair with Grave Salt in hand and the message Salted, it will not rise](docs/screenshots/grave-salt.png)

A cow corpse treated with Grave Salt. Aim at it and the action bar says it will not rise.

![Carrion Marrow, Grave Salt and Bone Broth in item frames on a spruce wall between two torches](docs/screenshots/marrow-and-broth.png)

Carrion Marrow from ferals, and the Grave Salt and Bone Broth made from it.

## Fire and water

A burning body smoulders for about a second and never rises, and its loot is cooked as it is released, so raw beef becomes steak. Lava destroys the body and its loot. Bodies fall with gravity, float in water, and keep counting down while you are away.

![A pig corpse in flames with a cooked porkchop beside it](docs/screenshots/burning-corpse.png)

One pig corpse is on fire. The other has already burned and left a cooked porkchop.

![A brown horse corpse floating on its side in a pond](docs/screenshots/floating-corpse.png)

A horse corpse floats on a pond.

## Pets and settings

Tamed pets, including saddled camels, leave no body unless `tamedAnimalsLeaveCorpses` is on. Four advancements track the loop: Carrionwake for handling a body, Still Fresh for harvesting one in time, Wake the Dead for letting one rise and Laid to Rest for salting one.

![A wolf corpse with a red collar on the grass beside a house](docs/screenshots/config-in-use.png)

With tamedAnimalsLeaveCorpses turned on, a tamed wolf leaves a corpse that keeps its collar.

## Config

Carrionwake creates `config/carrionwake.json` on first launch. For single-player, quit Minecraft before editing and relaunch it afterward. For multiplayer, stop the server, edit its file and restart it. Players joining the server do not need to edit their own files.

When you upgrade, new settings use their defaults without appearing in your existing file. Add only the settings you want to change inside the existing braces. Keep your other entries, including unfamiliar keys. Separate entries with commas and leave the last one without a trailing comma.

Here is one file after adding four settings to an existing 45-second harvest time. It allows 15 seconds for a feral kill and hides the countdown. Keep any other settings in your own file.

```json
{
  "harvestSeconds": 45,
  "blightedSeconds": 15,
  "feralsHuntAnimals": true,
  "showCountdown": false,
  "fireCooksCorpses": true
}
```

If Carrionwake cannot parse the file, it uses defaults, leaves the file untouched and names it in the log. Fix the JSON and restart.

- `harvestSeconds`: seconds before a body rises. Default 30, clamped to 1 to 600.
- `blightedSeconds`: seconds before a body left by a feral's kill rises. Default 10, clamped to 1 to 600.
- `feralsHuntAnimals`: whether ferals attack animals that leave bodies. Default true.
- `feralZombieSpeed`: movement speed of a feral. Default 0.32, clamped to 0.1 to 0.6.
- `babyAnimalsLeaveCorpses`: whether baby animals leave an empty body. Default true.
- `tamedAnimalsLeaveCorpses`: whether tamed pets (wolves, cats, parrots, horses and saddled camels) leave a body. Default false.
- `fireCooksCorpses`: whether fire and lava deal with a body as described above. Default true.
- `showCountdown`: whether the action bar shows the seconds left. Default true.

## Compatibility

Carrionwake is built for every cell in this matrix from one source tree:

| Minecraft | Loader | Loader version | Java |
| --- | --- | --- | --- |
| 1.20.1 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 17 |
| 1.20.1 | Forge | Forge 47.3.0 or newer | 17 |
| 1.21.1 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 21 |
| 1.21.1 | NeoForge | NeoForge 21.1.268 or newer | 21 |
| 1.21.11 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 21 |
| 1.21.11 | NeoForge | NeoForge 21.11.48 or newer | 21 |
| 26.4.1 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 25 |
| 26.4.1 | NeoForge | NeoForge 26.4.1.1-beta | 25 |

Install it on both the client and the server for multiplayer. Entity type tags under `data/carrionwake/tags/entity_type/` (`entity_types/` on 1.20.1) let data packs and other mods change which mobs leave bodies and how they rise. Players are never affected.

- `carrionwake:no_corpse`: mobs that drop their loot as normal. This wins over everything else. Skeleton horses, zombie horses, camel husks, happy ghasts, nautiluses, zombie nautiluses, armadillos, bees, axolotls, frogs, turtles, striders and sniffers are in it by default.
- `carrionwake:leaves_corpse`: mobs that are not animals but should leave a body, for example `minecraft:iron_golem` or a modded creature.
- `carrionwake:rises_as/cow`, `pig`, `sheep`, `fowl`, `horse`, `hound` and `bear`: which feral body an animal rises with. An animal in none of them rises as a hound with a wolf's skin.

## Development

Use JDK 25 or newer to run Gradle. Minecraft 1.20.1 compiles for Java 17, 1.21.1 and 1.21.11 for Java 21, and 26.4.1 for Java 25.

```sh
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.20.1:test :fabric:1.20.1:build
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.20.1:test :forge:1.20.1:build
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :26.4.1:test :neoforge:26.4.1:build
./scripts/capture.sh
```

Stonecutter selects the game version and Architectury Loom selects the loader branch (`fabric`, `forge` or `neoforge`). `test` runs the shared JUnit tests against the selected Minecraft version and `build` packages that cell's jar under `versions/<minecraft>/build/libs/` or `<loader>/versions/<minecraft>/build/libs/`. `scripts/capture.sh` rebuilds `docs/screenshots/` in and around a plains village of a fixed seed on Xvfb. See [AGENTS.md](AGENTS.md) for conventions.

## Licence

MIT. See [LICENSE](LICENSE).

[Contribute](CONTRIBUTING.md) · [Report a security issue](https://github.com/cjber/carrionwake/security/policy)

## Support

Free, with nothing locked behind it. If it saves you time, you can [sponsor me on GitHub](https://github.com/sponsors/cjber), which takes no fees, or [buy me a coffee on Ko-fi](https://ko-fi.com/cjber). For help or bug reports, [join me on Discord](https://discord.gg/FpHugGxRJY) or [open an issue](https://github.com/cjber/carrionwake/issues).

[![Join me on Discord](https://raw.githubusercontent.com/cjber/forever-core/main/docs/discord-button.png)](https://discord.gg/FpHugGxRJY) [![Sponsor me on GitHub](https://raw.githubusercontent.com/cjber/forever-core/main/docs/github-sponsors-button.png)](https://github.com/sponsors/cjber) [![Support me on Ko-fi](https://raw.githubusercontent.com/cjber/forever-core/main/docs/kofi-button.png)](https://ko-fi.com/cjber)

Made by Cillian Berragan · [cillian.dev](https://cillian.dev/) · [GitHub](https://github.com/cjber)
