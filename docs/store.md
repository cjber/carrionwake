[![Source on GitHub](https://img.shields.io/badge/source-GitHub-181717?logo=github)](https://github.com/cjber/carrionwake) [![Discord](https://img.shields.io/badge/help-Discord-5865F2?logo=discord&logoColor=white)](https://discord.gg/FpHugGxRJY)

Carrionwake is a mod for Minecraft 1.20.1, 1.21.1, 1.21.11 and 26.4.1, on Fabric, Forge and NeoForge, in which a dead animal leaves a body instead of its loot. Right-click the body within 30 seconds to collect the drops, or it rises as a feral: an undead version of the animal that hunts the rest of the herd.

![A Feral Mooshroom and a Feral Horse over a sheep corpse between two torches at the edge of a village at sunset](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/feral-outbreak.png)

A Feral Mooshroom and a Feral Horse stand over a sheep they killed at the edge of the village. Left alone, it rises too.

## Harvest the body before it rises

Any animal leaves a body where it dies, including modded ones. Right-click it with an empty hand or any item but Grave Salt to collect the loot it would have dropped. Saddles, horse armour, carried items and experience still drop at death. Look at a body from within five blocks and the action bar shows the seconds left, and smoke rises from it in the last ten.

![A pig corpse under the crosshair with smoke rising from it and the seconds before it rises shown above the hotbar](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/countdown-hint.png)

Aiming at a pig corpse shows the seconds left before it rises, and smoke rises from it in the last ten.

![Mutton and wool on the grass in front of a sheep corpse, with a Still Fresh advancement message](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/harvest-loot.png)

Harvesting three sheep corpses in time drops their wool and mutton and earns the Still Fresh advancement.

## Every animal rises as its own kind

A body left too long loses its loot and rises as a feral, named after its animal, so a cow becomes a Feral Cow. Ferals come in seven bodies (cattle, swine, sheep and goats, fowl, mounts, hounds and bears), and every species keeps its own look: a fox stays orange with black socks, a panda keeps its patches, a goat its horns and beard, and mushrooms rot on a mooshroom's back. They are faster than zombies, larger animals make tougher ones, and babies rise as small, quick ferals. On Peaceful the body decays and nothing rises.

![A Feral Cow with a baby feral cow beside it, Mooshroom, Pig, Sheep, Goat and Chicken closing on a fenced pen at sunset, past a cow they killed](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/ferals-farm.png)

A pack of farm ferals, including a small baby feral cow, closes on a pen. Each keeps its animal's look: the mooshroom's rotting mushrooms, the goat's horns, the chicken's comb.

![A Feral Horse, Donkey, Mule, Llama, Trader Llama and Camel trampling a wheat field past a downed horse](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/ferals-mounts.png)

Mounts rise on one long necked body with a bare skull, each in its own coat, and trample the wheat past a downed horse.

![A Feral Wolf, Fox, Cat, Ocelot, Rabbit, Polar Bear and Panda around a dead fox in a snowy spruce wood at dusk](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/ferals-wild.png)

Wolves, foxes, cats and rabbits rise as lean hounds, polar bears and pandas as bulky bears, and each keeps its coat.

![A Feral Cow and more ferals running over a hilltop at sunset, past a cow corpse on its back](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/feral-zombie.png)

A Feral Cow and other ferals run over a hilltop at sunset, past a cow corpse that has not risen yet.

## Ferals hunt the herd

A feral goes after other animals as well as players. An animal it kills leaves a blighted body that gives off sculk souls and rises after 10 seconds instead of 30, so one feral left alone in a pasture turns the herd. Tamed pets are left alone.

![A Feral Wolf beside the sheep it killed, with sculk souls over the corpse and the seconds before it rises](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/blighted-corpse.png)

A Feral Wolf's kill gives off sculk souls and has only seconds left before it rises.

## Salt, marrow and broth

Ferals drop Carrion Marrow. Craft it with bone meal into two Grave Salt, and use the salt on a body to lay it to rest: it never rises and keeps its loot until you collect it. Marrow with a brown mushroom and a bowl makes Bone Broth, which fills six hunger and gives ten seconds of Regeneration.

![A cow corpse under the crosshair with Grave Salt in hand and the message Salted, it will not rise](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/grave-salt.png)

A cow corpse treated with Grave Salt. Aim at it and the action bar says it will not rise.

![Carrion Marrow, Grave Salt and Bone Broth in item frames on a spruce wall between two torches](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/marrow-and-broth.png)

Carrion Marrow from ferals, and the Grave Salt and Bone Broth made from it.

## Fire and water

A burning body smoulders for about a second and never rises, and its loot is cooked as it is released, so raw beef becomes steak. Lava destroys the body and its loot. Bodies fall with gravity, float in water, and keep counting down while you are away.

![A pig corpse in flames with a cooked porkchop beside it](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/burning-corpse.png)

One pig corpse is on fire. The other has already burned and left a cooked porkchop.

![A brown horse corpse floating on its side in a pond](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/floating-corpse.png)

A horse corpse floats on a pond.

## Pets and settings

Tamed pets, including saddled camels, leave no body unless you turn that on. The server file `config/carrionwake.json` sets the harvest window, the blighted window, feral speed, whether ferals hunt, baby and pet bodies, the fire rule and the countdown. Four advancements track the loop: handling a body, harvesting one in time, letting one rise and salting one.

![A wolf corpse with a red collar on the grass beside a house](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/config-in-use.png)

With tamedAnimalsLeaveCorpses turned on, a tamed wolf leaves a corpse that keeps its collar.

## Compatibility

Carrionwake is built for Minecraft 1.20.1, 1.21.1, 1.21.11 and 26.4.1.

- 1.20.1: Fabric with Fabric Loader 0.20.1 or newer and Fabric API, or Forge 47.3.0 or newer, on Java 17.
- 1.21.1: Fabric with Fabric Loader 0.20.1 or newer and Fabric API, or NeoForge 21.1.268 or newer, on Java 21.
- 1.21.11: Fabric with Fabric Loader 0.20.1 or newer and Fabric API, or NeoForge 21.11.48 or newer, on Java 21.
- 26.4.1: Fabric with Fabric Loader 0.20.1 or newer and Fabric API, or NeoForge 26.4.1.1-beta, on Java 25.

Install it on both the client and the server for multiplayer; singleplayer needs only the client. Data packs and other mods can choose which mobs leave bodies, and which body a modded animal rises with, through entity type tags.

## Support

Free, with nothing locked behind it. If it saves you time, you can [sponsor me on GitHub](https://github.com/sponsors/cjber), which takes no fees, or [buy me a coffee on Ko-fi](https://ko-fi.com/cjber). For help or bug reports, [join me on Discord](https://discord.gg/FpHugGxRJY) or [open an issue](https://github.com/cjber/carrionwake/issues).

[![Join me on Discord](https://raw.githubusercontent.com/cjber/forever-core/main/docs/discord-button.png)](https://discord.gg/FpHugGxRJY) [![Sponsor me on GitHub](https://raw.githubusercontent.com/cjber/forever-core/main/docs/github-sponsors-button.png)](https://github.com/sponsors/cjber) [![Support me on Ko-fi](https://raw.githubusercontent.com/cjber/forever-core/main/docs/kofi-button.png)](https://ko-fi.com/cjber)

Made by Cillian Berragan · [cillian.dev](https://cillian.dev/) · [GitHub](https://github.com/cjber)
