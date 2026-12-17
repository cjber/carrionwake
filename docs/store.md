# Carrionwake

Carrionwake is a Fabric mod for Minecraft 1.20.1. When an animal dies it leaves a body instead of dropping its loot. Right-click the body within 30 seconds to collect the drops. Leave it too long and the loot is lost and a feral zombie rises in its place.

Any animal leaves a body, including modded ones; skeleton and zombie horses drop their loot as normal. Saddles, horse armour, carried items and experience still drop at death. Look at a body from within five blocks and the action bar shows the seconds left; smoke rises from it in the last ten seconds.

A feral zombie is a rotting version of its animal, with greyed hide, bare ribs and glowing eyes, and is named after it, so a cow becomes a Feral Cow. It is faster than an ordinary zombie and larger animals make tougher ones. On Peaceful the body decays and nothing rises.

Fire is the other answer. A burning body smoulders for about a second, never rises, and its loot is cooked as it is released, so raw beef becomes steak. Lava destroys the body and its loot.

Baby animals leave empty bodies, tamed pets leave none, bodies float in water and fall with gravity, and time passes while you are away. Three advancements track handling a body, harvesting one in time and letting one rise.

Packs and other mods can use the entity type tags `carrionwake:no_corpse` and `carrionwake:leaves_corpse` to choose which mobs leave bodies. `config/carrionwake.json` sets the window, the zombie speed, baby and pet bodies, the fire rule and the countdown.

Requires Fabric Loader 0.20.1 or newer and Fabric API. Install on both client and server for multiplayer.

## Screenshots

![A zombie named Feral Cow and more feral zombies running over a hilltop at sunset, past a cow corpse on the grass](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/feral-zombie.png)

A Feral Cow leads more risen animals over a hilltop at sunset. The cow corpse in front has not risen yet and smokes as its time runs out.

![A pig corpse under the crosshair with the text Rises in 24s above the hotbar](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/countdown-hint.png)

Aiming at a pig corpse shows the seconds left before it rises.

![Mutton and brown, black and white wool on the grass in front of a sheep corpse, with a Still Fresh advancement message](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/harvest-loot.png)

Harvesting three sheep corpses in time drops their wool and mutton and earns the Still Fresh advancement.

![A pig corpse in flames with a cooked porkchop in front of it](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/burning-corpse.png)

One pig corpse is on fire. The other has already burned and left a cooked porkchop.

![A brown horse corpse floating on its side in a pond](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/floating-corpse.png)

A horse corpse floats on a pond.

![A wolf corpse with a red collar on the grass beside a house](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/config-in-use.png)

With tamedAnimalsLeaveCorpses turned on, a tamed wolf leaves a corpse that keeps its collar.
